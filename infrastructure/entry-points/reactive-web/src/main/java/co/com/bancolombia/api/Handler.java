package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.RegistrarSolicitudRequestDTO;
import co.com.bancolombia.api.dto.SolicitudResponseDTO;
import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.usecase.solicitud.RegistrarSolicitudUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.logging.Level;
import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class Handler {
    private static final Logger log = Logger.getLogger(Handler.class.getName());

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;

    public Mono<ServerResponse> registrarSolicitud(ServerRequest serverRequest) {
        log.log(Level.INFO, "[HU-02][HANDLER] Recibida petición POST {0}", serverRequest.path());
        return serverRequest.bodyToMono(RegistrarSolicitudRequestDTO.class)
                .map(this::toDomain)
                .flatMap(registrarSolicitudUseCase::ejecutar)
                .map(this::toResponseDTO)
                .flatMap(dto -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    private SolicitudPrestamo toDomain(RegistrarSolicitudRequestDTO dto) {
        return new SolicitudPrestamo(
                null,
                dto.getDocumentoIdentidad(),
                dto.getMonto(),
                dto.getPlazoMeses(),
                dto.getTipoPrestamo(),
                SolicitudPrestamo.ESTADO_PENDIENTE_REVISION
        );
    }

    private SolicitudResponseDTO toResponseDTO(SolicitudPrestamo domain) {
        return SolicitudResponseDTO.builder()
                .id(domain.getId())
                .documentoIdentidad(domain.getDocumentoIdentidad())
                .monto(domain.getMonto())
                .plazoMeses(domain.getPlazoMeses())
                .tipoPrestamo(domain.getTipoPrestamo())
                .estado(domain.getEstado())
                .build();
    }
}
