package co.com.bancolombia.r2dbc;

import co.com.bancolombia.r2dbc.entity.SolicitudPrestamoEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface SolicitudPrestamoReactiveRepository extends ReactiveCrudRepository<SolicitudPrestamoEntity, Long> {

    @Query("SELECT EXISTS(SELECT 1 FROM tipos_prestamo WHERE LOWER(nombre) = LOWER(:tipoPrestamo))")
    Mono<Boolean> existsTipoPrestamo(@Param("tipoPrestamo") String tipoPrestamo);
}
