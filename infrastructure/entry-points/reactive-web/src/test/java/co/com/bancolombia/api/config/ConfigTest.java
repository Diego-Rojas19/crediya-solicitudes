package co.com.bancolombia.api.config;

import co.com.bancolombia.api.Handler;
import co.com.bancolombia.api.RouterRest;
import co.com.bancolombia.api.dto.RegistrarSolicitudRequestDTO;
import co.com.bancolombia.api.exception.GlobalExceptionHandler;
import co.com.bancolombia.model.solicitud.SolicitudPrestamo;
import co.com.bancolombia.usecase.solicitud.RegistrarSolicitudUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class ConfigTest {

    private static final String JWT_SECRET = "CrediYaClaveSecretaSuperSeguraParaFirmarTokensJWT2026!";

    private RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        registrarSolicitudUseCase = Mockito.mock(RegistrarSolicitudUseCase.class);
        GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();
        Handler handler = new Handler(registrarSolicitudUseCase, globalExceptionHandler);
        RouterRest routerRest = new RouterRest();
        JwtAuthenticationWebFilter jwtFilter = new JwtAuthenticationWebFilter(JWT_SECRET, new ObjectMapper());

        webTestClient = WebTestClient.bindToRouterFunction(routerRest.solicitudRouterFunction(handler))
                .webFilter(jwtFilter)
                .build();
    }

    private String generarTokenCliente(String documento) {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(documento)
                .claim("rol", "CLIENTE")
                .claim("documentoIdentidad", documento)
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(key)
                .compact();
    }

    @Test
    void debeResponder201AlRegistrarSolicitudConTokenClienteValido() {
        RegistrarSolicitudRequestDTO request = RegistrarSolicitudRequestDTO.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("15000000"))
                .plazoMeses(24)
                .tipoPrestamo("Libre inversi\u00f3n")
                .build();

        SolicitudPrestamo registrada = new SolicitudPrestamo(
                1L,
                "1020304050",
                new BigDecimal("15000000"),
                24,
                "Libre inversi\u00f3n",
                SolicitudPrestamo.ESTADO_PENDIENTE_REVISION
        );

        when(registrarSolicitudUseCase.ejecutar(any(SolicitudPrestamo.class), eq("CLIENTE"), eq("1020304050")))
                .thenReturn(Mono.just(registrada));

        webTestClient.post()
                .uri("/api/v1/solicitud")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + generarTokenCliente("1020304050"))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void debeResponder401CuandoFaltaTokenBearer() {
        RegistrarSolicitudRequestDTO request = RegistrarSolicitudRequestDTO.builder()
                .documentoIdentidad("1020304050")
                .monto(new BigDecimal("15000000"))
                .plazoMeses(24)
                .tipoPrestamo("Libre inversi\u00f3n")
                .build();

        webTestClient.post()
                .uri("/api/v1/solicitud")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();
    }
}