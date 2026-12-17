package unla.epicentro.controllers.api;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import unla.epicentro.dtos.PlatoDTO;
import unla.epicentro.dtos.ErrorApi;
import unla.epicentro.entities.Plato;
import unla.epicentro.entities.UnidadDeVenta;
import unla.epicentro.repositories.UnidadDeVentaRepository;
import unla.epicentro.services.PlatoService;
import unla.epicentro.services.UsuarioService;

@RestController
@RequestMapping(value = "/api/platos", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Platos", description = "Platos activos de la unidad del responsable autenticado. Responsable: Leandro Enrique.")
@SecurityRequirement(name = "basicAuth")
@ApiResponse(responseCode = "401", description = "Credenciales ausentes o incorrectas", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorApi.class), examples = @ExampleObject(value = "{\"status\":401,\"mensaje\":\"Credenciales ausentes o incorrectas\"}")))
@ApiResponse(responseCode = "403", description = "El usuario no tiene el rol RESPONSABLE", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorApi.class), examples = @ExampleObject(value = "{\"status\":403,\"mensaje\":\"El usuario no tiene el rol requerido\"}")))
@ApiResponse(responseCode = "404", description = "El responsable no tiene una unidad asociada", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorApi.class), examples = @ExampleObject(value = "{\"status\":404,\"mensaje\":\"No tenés una unidad asociada\"}")))
public class PlatoRestController {

	private final PlatoService platoService;
	private final UsuarioService usuarioService;
	private final UnidadDeVentaRepository unidadRepository;

	public PlatoRestController(PlatoService platoService, UsuarioService usuarioService,
			UnidadDeVentaRepository unidadRepository) {
		this.platoService = platoService;
		this.usuarioService = usuarioService;
		this.unidadRepository = unidadRepository;
	}

	@GetMapping
	@Operation(summary = "Buscar platos por nombre y rango de precios",
			description = "Combina los tres filtros con AND. Todos son opcionales; sin filtros devuelve los platos activos de la unidad propia. Nombre parcial sin distinguir mayúsculas y precios inclusivos.")
	@ApiResponse(responseCode = "200", description = "Listado de platos; lista vacía si no hay coincidencias",
			content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
					array = @ArraySchema(schema = @Schema(implementation = PlatoDTO.class)),
					examples = {
							@ExampleObject(name = "Con resultados", value = """
									[{"id":1,"nombre":"Hamburguesa clásica","precio":8500,"costo":3500}]
									"""),
							@ExampleObject(name = "Sin coincidencias", value = "[]")
					}))
	@ApiResponse(responseCode = "400", description = "Precio inválido o mínimo mayor que máximo", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorApi.class), examples = @ExampleObject(value = "{\"status\":400,\"mensaje\":\"Datos de entrada inválidos\"}")))
	public List<PlatoDTO> buscar(
			@Parameter(description = "Parte del nombre", example = "Hamburguesa") @RequestParam(required = false) String nombre,
			@Parameter(description = "Precio mínimo inclusivo", example = "1000") @RequestParam(required = false) BigDecimal precioMin,
			@Parameter(description = "Precio máximo inclusivo", example = "10000") @RequestParam(required = false) BigDecimal precioMax,
			Principal principal) {
		try {
			return platoService.buscar(unidadDe(principal), nombre, precioMin, precioMax).stream()
					.map(this::convertirDTO).toList();
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crear un plato en la unidad propia",
			description = "Exige nombre, precio y costo positivos. El costo no puede superar al precio ni repetirse un nombre activo en la misma unidad.")
	@ApiResponse(responseCode = "201", description = "Plato creado", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PlatoDTO.class), examples = @ExampleObject(value = "{\"id\":25,\"nombre\":\"Milanesa con papas\",\"precio\":9500,\"costo\":4200}")))
	@ApiResponse(responseCode = "400", description = "Datos inválidos o nombre activo repetido", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorApi.class), examples = @ExampleObject(value = "{\"status\":400,\"mensaje\":\"Datos de entrada inválidos\"}")))
	public PlatoDTO crear(@Valid @RequestBody PlatoDTO dto, Principal principal) {
		try {
			return convertirDTO(platoService.crear(dto, unidadDe(principal)));
		} catch (IllegalArgumentException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
		}
	}

	private PlatoDTO convertirDTO(Plato plato) {
		PlatoDTO dto = new PlatoDTO();
		dto.setId(plato.getId());
		dto.setNombre(plato.getNombre());
		dto.setPrecio(plato.getPrecio());
		dto.setCosto(plato.getCosto());
		return dto;
	}

	private UnidadDeVenta unidadDe(Principal principal) {
		return unidadRepository.findByResponsable(usuarioService.getPersona(principal.getName()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tenés una unidad asociada"));
	}
}
