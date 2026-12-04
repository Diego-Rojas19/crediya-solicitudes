package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.ErrorResponseDTO;
import co.com.bancolombia.api.dto.RegistrarSolicitudRequestDTO;
import co.com.bancolombia.api.dto.SolicitudResponseDTO;
import co.com.bancolombia.api.exception.GlobalExceptionHandler;
import co.com.bancolombia.model.exception.SolicitudDomainException;
import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.usecase.solicitud.RegistrarSolicitudUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterRestTest {

    @Mock
    private RegistrarSolicitudUseCase registrarSolicitudUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();
        Handler handler = new Handler(registrarSolicitudUseCase, globalExceptionHandler);
        RouterRest routerRest = new RouterRest();
        webTestClient = WebTestClient.bindToRouterFunction(routerRest.solicitudRouterFunction(handler))
                .build();
    }

    @Test
    void debeRegistrarSolicitudConEstado201() {
        RegistrarSolicitudRequestDTO request = RegistrarSolicitudRequestDTO.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("15000000"))
                .plazoMeses(24)
                .tipoPrestamo("Libre inversión")
                .build();

        SolicitudPrestamo registrada = new SolicitudPrestamo(
                1L,
                "1020304050",
                new BigDecimal("15000000"),
                24,
                "Libre inversión",
                SolicitudPrestamo.ESTADO_PENDIENTE_REVISION
        );

        when(registrarSolicitudUseCase.ejecutar(any(SolicitudPrestamo.class), eq("CLIENTE"), eq("1020304050")))
                .thenReturn(Mono.just(registrada));

        webTestClient.post()
                .uri("/api/v1/solicitud")
                .header("X-User-Role", "CLIENTE")
                .header("X-User-Document", "1020304050")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SolicitudResponseDTO.class)
                .value(res -> {
                    assert res.getId().equals(1L);
                    assert SolicitudPrestamo.ESTADO_PENDIENTE_REVISION.equals(res.getEstado());
                });
    }

    @Test
    void debeResponder403CuandoRolNoEsClienteOTitularidadEsInvalida() {
        RegistrarSolicitudRequestDTO request = RegistrarSolicitudRequestDTO.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("15000000"))
                .plazoMeses(24)
                .tipoPrestamo("Libre inversión")
                .build();

        when(registrarSolicitudUseCase.ejecutar(any(SolicitudPrestamo.class), eq("ASESOR"), eq("1020304050")))
                .thenReturn(Mono.error(new SolicitudDomainException(
                        "ROL_NO_AUTORIZADO",
                        "Solo un usuario con rol cliente puede registrar solicitudes de préstamo."
                )));

        webTestClient.post()
                .uri("/api/v1/solicitud")
                .header("X-User-Role", "ASESOR")
                .header("X-User-Document", "1020304050")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isForbidden()
                .expectBody(ErrorResponseDTO.class)
                .value(err -> {
                    assert "ROL_NO_AUTORIZADO".equals(err.getCodigo());
                });
    }

    @Test
    void debeResponder404CuandoTipoPrestamoNoExiste() {
        RegistrarSolicitudRequestDTO request = RegistrarSolicitudRequestDTO.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("15000000"))
                .plazoMeses(24)
                .tipoPrestamo("NoExiste")
                .build();

        when(registrarSolicitudUseCase.ejecutar(any(SolicitudPrestamo.class), eq("CLIENTE"), eq("1020304050")))
                .thenReturn(Mono.error(new SolicitudDomainException(
                        "TIPO_PRESTAMO_INVALIDO",
                        "El tipo de préstamo especificado no existe."
                )));

        webTestClient.post()
                .uri("/api/v1/solicitud")
                .header("X-User-Role", "CLIENTE")
                .header("X-User-Document", "1020304050")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(ErrorResponseDTO.class)
                .value(err -> {
                    assert "TIPO_PRESTAMO_INVALIDO".equals(err.getCodigo());
                });
    }
}