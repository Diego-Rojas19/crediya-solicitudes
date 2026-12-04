package co.com.bancolombia.model.solicitud;

import java.math.BigDecimal;

public class SolicitudPrestamo {
    public static final String ESTADO_PENDIENTE_REVISION = "Pendiente de revisión";

    private final Long id;
    private final String documentoIdentidad;
    private final BigDecimal monto;
    private final Integer plazoMeses;
    private final String tipoPrestamo;
    private final String estado;

    public SolicitudPrestamo(
            Long id,
            String documentoIdentidad,
            BigDecimal monto,
            Integer plazoMeses,
            String tipoPrestamo,
            String estado) {
        this.id = id;
        this.documentoIdentidad = documentoIdentidad;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tipoPrestamo = tipoPrestamo;
        this.estado = estado != null ? estado : ESTADO_PENDIENTE_REVISION;
    }

    public SolicitudPrestamo conEstadoPendienteRevision() {
        return new SolicitudPrestamo(
                this.id,
                this.documentoIdentidad,
                this.monto,
                this.plazoMeses,
                this.tipoPrestamo,
                ESTADO_PENDIENTE_REVISION
        );
    }

    public Long getId() { return id; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public BigDecimal getMonto() { return monto; }
    public Integer getPlazoMeses() { return plazoMeses; }
    public String getTipoPrestamo() { return tipoPrestamo; }
    public String getEstado() { return estado; }
}
