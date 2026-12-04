package co.com.bancolombia.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta al registrar una solicitud de prestamo")
public class SolicitudResponseDTO {

    @Schema(description = "Identificador unico de la solicitud", example = "1")
    private Long id;

    @Schema(description = "Documento de identidad del cliente", example = "1020304050")
    private String documentoIdentidad;

    @Schema(description = "Monto solicitado", example = "15000000")
    private BigDecimal monto;

    @Schema(description = "Plazo en meses", example = "24")
    private Integer plazoMeses;

    @Schema(description = "Tipo de prestamo", example = "Libre inversion")
    private String tipoPrestamo;

    @Schema(description = "Estado actual de la solicitud", example = "Pendiente de revision")
    private String estado;
}