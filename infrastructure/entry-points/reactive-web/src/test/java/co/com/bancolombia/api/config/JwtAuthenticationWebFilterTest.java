package co.com.bancolombia.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationWebFilterTest {

    private static final String SECRET = "CrediYaClaveSecretaSuperSeguraParaFirmarTokensJWT2026!";
    private static final String OTHER_SECRET = "OtraClaveSecretaDiferenteParaProbarFirmaInvalida2026!";
    private JwtAuthenticationWebFilter filter;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationWebFilter(SECRET, new ObjectMapper());
        secretKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void debeExtraerRolYDocumentoCuandoTokenEsValido() {
        String token = Jwts.builder()
                .subject("1020304050")
                .claim("rol", "CLIENTE")
                .claim("documentoIdentidad", "1020304050")
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(secretKey)
                .compact();

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/solicitud")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build()
        );

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        WebFilterChain chain = ex -> {
            chainInvoked.set(true);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertTrue(chainInvoked.get());
        assertEquals("CLIENTE", exchange.getAttribute(JwtAuthenticationWebFilter.ATTR_ROL_USUARIO));
        assertEquals("1020304050", exchange.getAttribute(JwtAuthenticationWebFilter.ATTR_DOCUMENTO_AUTENTICADO));
    }

    @Test
    void debeRechazarCon401CuandoFirmaDeTokenEsInvalida() {
        SecretKey otherKey = Keys.hmacShaKeyFor(OTHER_SECRET.getBytes(StandardCharsets.UTF_8));
        String tokenFirmaInvalida = Jwts.builder()
                .subject("1020304050")
                .claim("rol", "CLIENTE")
                .claim("documentoIdentidad", "1020304050")
                .signWith(otherKey)
                .compact();

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/solicitud")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFirmaInvalida)
                        .build()
        );

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        WebFilterChain chain = ex -> {
            chainInvoked.set(true);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertFalse(chainInvoked.get());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void debePermitirRutasDeDocumentacionSinToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/doc/swagger-ui.html").build()
        );

        AtomicBoolean chainInvoked = new AtomicBoolean(false);
        WebFilterChain chain = ex -> {
            chainInvoked.set(true);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain))
                .verifyComplete();

        assertTrue(chainInvoked.get());
    }
}