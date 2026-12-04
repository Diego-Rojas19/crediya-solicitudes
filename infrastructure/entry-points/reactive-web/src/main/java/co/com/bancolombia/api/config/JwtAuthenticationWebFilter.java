package co.com.bancolombia.api.config;

import co.com.bancolombia.api.dto.ErrorResponseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
@Order(1)
public class JwtAuthenticationWebFilter implements WebFilter {
    private static final Logger log = Logger.getLogger(JwtAuthenticationWebFilter.class.getName());
    private static final String BEARER_PREFIX = "Bearer ";
    public static final String ATTR_ROL_USUARIO = "rolUsuario";
    public static final String ATTR_DOCUMENTO_AUTENTICADO = "documentoAutenticado";

    private final SecretKey secretKey;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationWebFilter(
            @Value("${security.jwt.secret:CrediYaClaveSecretaSuperSeguraParaFirmarTokensJWT2026!}") String secret,
            ObjectMapper objectMapper) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (esRutaPublica(path) || HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.log(Level.WARNING, "[HU-03][JWT] Token Bearer ausente o con formato inválido en path={0}", path);
            return responderNoAutorizado(exchange, "TOKEN_AUSENTE", "Se requiere un token de autenticación Bearer.");
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String rol = extraerClaimTexto(claims, "rol", "role");
            String documento = extraerClaimTexto(claims, "documentoIdentidad", "documento");
            if (documento == null || documento.isBlank()) {
                documento = claims.getSubject();
            }

            if (rol != null && !rol.isBlank()) {
                exchange.getAttributes().put(ATTR_ROL_USUARIO, rol.trim());
            }
            if (documento != null && !documento.isBlank()) {
                exchange.getAttributes().put(ATTR_DOCUMENTO_AUTENTICADO, documento.trim());
            }

            log.log(Level.INFO, "[HU-03][JWT] Token validado correctamente para rol={0} en path={1}",
                    new Object[]{rol, path});
            return chain.filter(exchange);
        } catch (JwtException | IllegalArgumentException ex) {
            log.log(Level.WARNING, "[HU-03][JWT] Token inválido o expirado en path={0}: {1}",
                    new Object[]{path, ex.getMessage()});
            return responderNoAutorizado(exchange, "TOKEN_INVALIDO", "El token de autenticación es inválido o ha expirado.");
        }
    }

    private boolean esRutaPublica(String path) {
        return path.startsWith("/actuator")
                || path.startsWith("/api/doc")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/h2");
    }

    private String extraerClaimTexto(Claims claims, String... keys) {
        for (String key : keys) {
            Object value = claims.get(key);
            if (value != null && !value.toString().isBlank()) {
                return value.toString();
            }
        }
        return null;
    }

    private Mono<Void> responderNoAutorizado(ServerWebExchange exchange, String codigo, String mensaje) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bodyBytes;
        try {
            bodyBytes = objectMapper.writeValueAsBytes(ErrorResponseDTO.builder()
                    .codigo(codigo)
                    .mensaje(mensaje)
                    .build());
        } catch (JsonProcessingException e) {
            bodyBytes = ("{\"codigo\":\"" + codigo + "\",\"mensaje\":\"" + mensaje + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bodyBytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}