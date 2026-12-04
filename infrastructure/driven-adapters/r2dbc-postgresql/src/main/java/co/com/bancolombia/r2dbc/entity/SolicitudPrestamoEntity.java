package co.com.bancolombia.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("solicitudes_prestamo")
public class SolicitudPrestamoEntity {

    @Id
    private Long id;

    @Column("documento_identidad")
    private String documentoIdentidad;

    @Column("monto")
    private BigDecimal monto;

    @Column("plazo_meses")
    private Integer plazoMeses;

    @Column("tipo_prestamo")
    private String tipoPrestamo;

    @Column("estado")
    private String estado;
}
