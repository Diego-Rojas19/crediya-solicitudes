package co.com.bancolombia.model.exception;

public class SolicitudDomainException extends RuntimeException {
    private final String codigo;

    public SolicitudDomainException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
