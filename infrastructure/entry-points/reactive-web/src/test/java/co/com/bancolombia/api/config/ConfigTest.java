package co.com.bancolombia.api.config;

import co.com.bancolombia.api.Handler;
import co.com.bancolombia.api.RouterRest;
import co.com.bancolombia.api.dto.RegistrarSolicitudRequestDTO;
import co.com.bancolombia.api.dto.SolicitudResponseDTO;
import co.com.bancolombia.api.exception.GlobalExceptionHandler;
import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.usecase.solicitud.RegistrarSolicitudUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {RouterRest.class, Handler.class, GlobalExceptionHandler.class})
class ConfigTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private RegistrarSolicitudUseCase registrarSolicitudUseCase;

    @Test
    void debeResponder201AlRegistrarSolicitud() {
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

        when(registrarSolicitudUseCase.ejecutar(any(SolicitudPrestamo.class)))
                .thenReturn(Mono.just(registrada));

        webTestClient.post()
                .uri("/api/v1/solicitud")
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
}
