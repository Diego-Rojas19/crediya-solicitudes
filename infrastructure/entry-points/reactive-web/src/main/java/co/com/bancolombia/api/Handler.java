package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.RegistrarSolicitudRequestDTO;
import co.com.bancolombia.api.dto.SolicitudResponseDTO;
import co.com.bancolombia.api.exception.GlobalExceptionHandler;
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
    private static final String ATTR_ROL_USUARIO = "rolUsuario";
    private static final String ATTR_DOCUMENTO_AUTENTICADO = "documentoAutenticado";
    private static final String HEADER_ROL_USUARIO = "X-User-Role";
    private static final String HEADER_DOCUMENTO_AUTENTICADO = "X-User-Document";

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private final GlobalExceptionHandler globalExceptionHandler;

    public Mono<ServerResponse> registrarSolicitud(ServerRequest serverRequest) {
        log.log(Level.INFO, "[HU-03][HANDLER] Recibida peticion POST {0}", serverRequest.path());

        String rolUsuario = extraerDato(serverRequest, ATTR_ROL_USUARIO, HEADER_ROL_USUARIO);
        String documentoAutenticado = extraerDato(
                serverRequest,
                ATTR_DOCUMENTO_AUTENTICADO,
                HEADER_DOCUMENTO_AUTENTICADO
        );

        return serverRequest.bodyToMono(RegistrarSolicitudRequestDTO.class)
                .map(this::toDomain)
                .flatMap(solicitud -> {
                    Mono<SolicitudPrestamo> resultado = registrarSolicitudUseCase.ejecutar(
                            solicitud,
                            rolUsuario,
                            documentoAutenticado
                    );
                    return resultado != null ? resultado : Mono.empty();
                })
                .map(this::toResponseDTO)
                .flatMap(dto -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(error -> globalExceptionHandler.handleError(error, serverRequest));
    }

    private String extraerDato(ServerRequest request, String attributeKey, String headerName) {
        Object attrValue = request.attributes().get(attributeKey);
        if (attrValue != null && !attrValue.toString().isBlank()) {
            return attrValue.toString().trim();
        }
        String headerValue = request.headers().firstHeader(headerName);
        return (headerValue == null || headerValue.isBlank()) ? null : headerValue.trim();
    }

    private SolicitudPrestamo toDomain(RegistrarSolicitudRequestDTO dto) {
        return new SolicitudPrestamo(
                null,
                dto.getDocumentoIdentidad(),
                dto.getMonto(),
                dto.getPlazoMeses(),
                dto.getTipoPrestamo(),
                null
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