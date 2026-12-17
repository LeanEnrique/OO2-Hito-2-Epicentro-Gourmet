package unla.epicentro.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"status", "mensaje"})
public record ErrorApi(int status, String mensaje) {
}
