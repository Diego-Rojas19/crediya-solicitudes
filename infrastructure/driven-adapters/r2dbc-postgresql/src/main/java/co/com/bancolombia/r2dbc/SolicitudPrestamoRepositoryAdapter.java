package co.com.bancolombia.r2dbc;

import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.model.solicitud.gateways.SolicitudPrestamoRepository;
import co.com.bancolombia.model.solicitud.gateways.TipoPrestamoGateway;
import co.com.bancolombia.r2dbc.entity.SolicitudPrestamoEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class SolicitudPrestamoRepositoryAdapter implements SolicitudPrestamoRepository, TipoPrestamoGateway {
    private static final Logger log = Logger.getLogger(SolicitudPrestamoRepositoryAdapter.class.getName());

    private final SolicitudPrestamoReactiveRepository reactiveRepository;
    private final TransactionalOperator transactionalOperator;

    public SolicitudPrestamoRepositoryAdapter(
            SolicitudPrestamoReactiveRepository reactiveRepository,
            TransactionalOperator transactionalOperator) {
        this.reactiveRepository = reactiveRepository;
        this.transactionalOperator = transactionalOperator;
    }

    @Override
    public Mono<SolicitudPrestamo> guardar(SolicitudPrestamo solicitud) {
        log.log(Level.INFO, "[HU-02][R2DBC] Guardando solicitud en transacción reactiva con estado={0}",
                solicitud.getEstado());
        SolicitudPrestamoEntity entity = toEntity(solicitud);
        return transactionalOperator.transactional(
                reactiveRepository.save(entity)
                        .map(this::toDomain)
        );
    }

    @Override
    public Mono<Boolean> existeTipoPrestamo(String tipoPrestamo) {
        log.log(Level.INFO, "[HU-02][R2DBC] Consultando existencia de tipo de préstamo={0}", tipoPrestamo);
        return reactiveRepository.existsTipoPrestamo(tipoPrestamo);
    }

    private SolicitudPrestamoEntity toEntity(SolicitudPrestamo domain) {
        return SolicitudPrestamoEntity.builder()
                .id(domain.getId())
                .documentoIdentidad(domain.getDocumentoIdentidad())
                .monto(domain.getMonto())
                .plazoMeses(domain.getPlazoMeses())
                .tipoPrestamo(domain.getTipoPrestamo())
                .estado(domain.getEstado())
                .build();
    }

    private SolicitudPrestamo toDomain(SolicitudPrestamoEntity entity) {
        return new SolicitudPrestamo(
                entity.getId(),
                entity.getDocumentoIdentidad(),
                entity.getMonto(),
                entity.getPlazoMeses(),
                entity.getTipoPrestamo(),
                entity.getEstado()
        );
    }
}
