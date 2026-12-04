package co.com.bancolombia.usecase.solicitud;

import co.com.bancolombia.model.exception.SolicitudDomainException;
import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.model.solicitud.gateways.SolicitudPrestamoRepository;
import co.com.bancolombia.model.solicitud.gateways.TipoPrestamoGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegistrarSolicitudUseCase {
    private static final Logger log = Logger.getLogger(RegistrarSolicitudUseCase.class.getName());
    private static final String ROL_CLIENTE = "CLIENTE";

    private final SolicitudPrestamoRepository solicitudRepository;
    private final TipoPrestamoGateway tipoPrestamoGateway;

    public RegistrarSolicitudUseCase(
            SolicitudPrestamoRepository solicitudRepository,
            TipoPrestamoGateway tipoPrestamoGateway) {
        this.solicitudRepository = solicitudRepository;
        this.tipoPrestamoGateway = tipoPrestamoGateway;
    }

    public Mono<SolicitudPrestamo> ejecutar(SolicitudPrestamo solicitud) {
        return ejecutar(solicitud, null, null);
    }

    public Mono<SolicitudPrestamo> ejecutar(
            SolicitudPrestamo solicitud,
            String rolUsuario,
            String documentoAutenticado) {
        if (solicitud == null) {
            return Mono.error(new SolicitudDomainException(
                    "SOLICITUD_NULA",
                    "La solicitud de préstamo es obligatoria."
            ));
        }

        String docMasked = enmascararDocumento(solicitud.getDocumentoIdentidad());
        log.log(Level.INFO, "[HU-03][TRACE] Iniciando registro de solicitud doc={0}, tipo={1}",
                new Object[]{docMasked, solicitud.getTipoPrestamo()});

        return validarAutorizacionCliente(solicitud, rolUsuario, documentoAutenticado)
                .then(validarDatos(solicitud))
                .flatMap(valida -> tipoPrestamoGateway.existeTipoPrestamo(valida.getTipoPrestamo().trim()))
                .flatMap(existe -> {
                    if (!Boolean.TRUE.equals(existe)) {
                        log.log(Level.WARNING, "[HU-03][TRACE] Tipo de préstamo no válido o inexistente: {0}",
                                solicitud.getTipoPrestamo());
                        return Mono.error(new SolicitudDomainException(
                                "TIPO_PRESTAMO_INVALIDO",
                                "El tipo de préstamo especificado no existe."
                        ));
                    }
                    SolicitudPrestamo listaParaGuardar = solicitud.conEstadoPendienteRevision();
                    return solicitudRepository.guardar(listaParaGuardar);
                })
                .doOnSuccess(guardada -> log.log(Level.INFO,
                        "[HU-03][TRACE] Solicitud registrada exitosamente con estado={0}",
                        guardada.getEstado()))
                .onErrorResume(SolicitudDomainException.class, ex -> {
                    log.log(Level.WARNING, "[HU-03][ERROR_CONTROLADO] codigo={0}, detalle={1}",
                            new Object[]{ex.getCodigo(), ex.getMessage()});
                    return Mono.error(ex);
                })
                .onErrorResume(ex -> {
                    log.log(Level.SEVERE, "[HU-03][ERROR_INESPERADO] Fallo al procesar la solicitud", ex);
                    return Mono.error(new SolicitudDomainException(
                            "ERROR_PROCESAMIENTO_SOLICITUD",
                            "No fue posible registrar la solicitud en este momento."
                    ));
                });
    }

    private Mono<Void> validarAutorizacionCliente(
            SolicitudPrestamo solicitud,
            String rolUsuario,
            String documentoAutenticado) {
        if (rolUsuario == null || rolUsuario.isBlank() || !ROL_CLIENTE.equalsIgnoreCase(rolUsuario.trim())) {
            return Mono.error(new SolicitudDomainException(
                    "ROL_NO_AUTORIZADO",
                    "Solo un usuario con rol cliente puede registrar solicitudes de préstamo."
            ));
        }

        String docSolicitado = solicitud.getDocumentoIdentidad() == null
                ? ""
                : solicitud.getDocumentoIdentidad().trim();
        String docToken = documentoAutenticado == null
                ? ""
                : documentoAutenticado.trim();

        if (docToken.isBlank() || !docToken.equals(docSolicitado)) {
            log.log(Level.WARNING, "[HU-03][TRACE] Intento de registrar solicitud para otro documento doc={0}",
                    enmascararDocumento(docSolicitado));
            return Mono.error(new SolicitudDomainException(
                    "TITULARIDAD_INVALIDA",
                    "El cliente solo puede crear solicitudes de préstamo para sí mismo."
            ));
        }

        return Mono.empty();
    }

    private Mono<SolicitudPrestamo> validarDatos(SolicitudPrestamo solicitud) {
        if (solicitud.getDocumentoIdentidad() == null || solicitud.getDocumentoIdentidad().isBlank()) {
            return Mono.error(new SolicitudDomainException(
                    "DOCUMENTO_OBLIGATORIO",
                    "El documento de identidad del cliente es obligatorio."
            ));
        }
        if (solicitud.getMonto() == null || solicitud.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(new SolicitudDomainException(
                    "MONTO_INVALIDO",
                    "El monto del préstamo debe ser mayor que cero."
            ));
        }
        if (solicitud.getPlazoMeses() == null || solicitud.getPlazoMeses() <= 0) {
            return Mono.error(new SolicitudDomainException(
                    "PLAZO_INVALIDO",
                    "El plazo del préstamo en meses debe ser mayor que cero."
            ));
        }
        if (solicitud.getTipoPrestamo() == null || solicitud.getTipoPrestamo().isBlank()) {
            return Mono.error(new SolicitudDomainException(
                    "TIPO_PRESTAMO_OBLIGATORIO",
                    "El tipo de préstamo es obligatorio."
            ));
        }
        return Mono.just(solicitud);
    }

    private String enmascararDocumento(String doc) {
        if (doc == null || doc.isBlank()) {
            return "***";
        }
        String limpio = doc.trim();
        if (limpio.length() <= 3) {
            return "***";
        }
        return "***" + limpio.substring(limpio.length() - 3);
    }
}