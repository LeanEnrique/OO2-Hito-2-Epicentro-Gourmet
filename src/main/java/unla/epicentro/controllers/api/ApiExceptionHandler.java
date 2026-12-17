package unla.epicentro.controllers.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import unla.epicentro.dtos.ErrorApi;

@RestControllerAdvice(basePackages = "unla.epicentro.controllers.api")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		String mensaje = "La solicitud no se pudo procesar";
		if (ex instanceof MethodArgumentNotValidException validacion) {
			mensaje = validacion.getBindingResult().getFieldErrors().stream()
					.map(error -> error.getField() + ": " + error.getDefaultMessage())
					.sorted().collect(java.util.stream.Collectors.joining("; "));
		} else if (ex instanceof HttpMessageNotReadableException) {
			mensaje = "El cuerpo JSON es inválido o contiene valores con formato incorrecto";
		} else if (ex instanceof MethodArgumentTypeMismatchException parametro) {
			mensaje = "El parámetro " + parametro.getName() + " tiene un formato inválido";
		} else if (ex instanceof ResponseStatusException estado && estado.getReason() != null) {
			mensaje = estado.getReason();
		} else if (HttpStatus.resolve(status.value()) != null) {
			mensaje = HttpStatus.valueOf(status.value()).getReasonPhrase();
		}
		return new ResponseEntity<>(new ErrorApi(status.value(), mensaje), headers, status);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorApi> negocio(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(new ErrorApi(400, ex.getMessage()));
	}
}
