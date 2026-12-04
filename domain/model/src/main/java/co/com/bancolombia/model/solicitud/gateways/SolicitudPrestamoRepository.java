package co.com.bancolombia.model.solicitud.gateways;

import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import reactor.core.publisher.Mono;

public interface SolicitudPrestamoRepository {
    Mono<SolicitudPrestamo> guardar(SolicitudPrestamo solicitud);
}
