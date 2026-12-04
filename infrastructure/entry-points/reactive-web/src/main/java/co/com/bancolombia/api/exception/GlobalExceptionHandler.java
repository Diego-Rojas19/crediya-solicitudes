package co.com.bancolombia.api.exception;

import co.com.bancolombia.api.dto.ErrorResponseDTO;
import co.com.bancolombia.model.exception.SolicitudDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class GlobalExceptionHandler {
    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

    public Mono<ServerResponse> handleError(Throwable error, ServerRequest request) {
        if (error instanceof SolicitudDomainException domainEx) {
            HttpStatus status = resolverEstado(domainEx.getCodigo());
            log.log(Level.WARNING, "[HU-03][API_ERROR_DOMINIO] path={0}, codigo={1}, status={2}",
                    new Object[]{request.path(), domainEx.getCodigo(), status.value()});

            return ServerResponse.status(status)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(ErrorResponseDTO.builder()
                            .codigo(domainEx.getCodigo())
                            .mensaje(domainEx.getMessage())
                            .build());
        }

        log.log(Level.SEVERE, "[HU-03][API_ERROR_INESPERADO] path=" + request.path(), error);
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ErrorResponseDTO.builder()
                        .codigo("ERROR_INTERNO")
                        .mensaje("Ocurrio un error al procesar la solicitud.")
                        .build());
    }

    private HttpStatus resolverEstado(String codigo) {
        if (codigo == null) {
            return HttpStatus.BAD_REQUEST;
        }
        return switch (codigo) {
            case "ROL_NO_AUTORIZADO", "TITULARIDAD_INVALIDA" -> HttpStatus.FORBIDDEN;
            case "TIPO_PRESTAMO_INVALIDO" -> HttpStatus.NOT_FOUND;
            case "ERROR_PROCESAMIENTO_SOLICITUD" -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}