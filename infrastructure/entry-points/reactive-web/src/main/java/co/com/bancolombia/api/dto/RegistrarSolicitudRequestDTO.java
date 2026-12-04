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
@Schema(description = "Payload para registrar una solicitud de préstamo")
public class RegistrarSolicitudRequestDTO {

    @Schema(description = "Documento de identidad del cliente", example = "1020304050")
    private String documentoIdentidad;

    @Schema(description = "Monto solicitado del préstamo", example = "15000000")
    private BigDecimal monto;

    @Schema(description = "Plazo del préstamo en meses", example = "24")
    private Integer plazoMeses;

    @Schema(description = "Tipo de préstamo solicitado", example = "Libre inversión")
    private String tipoPrestamo;
}
