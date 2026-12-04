package co.com.bancolombia.model.solicitud.gateways;

import reactor.core.publisher.Mono;

public interface TipoPrestamoGateway {
    Mono<Boolean> existeTipoPrestamo(String tipoPrestamo);
}
