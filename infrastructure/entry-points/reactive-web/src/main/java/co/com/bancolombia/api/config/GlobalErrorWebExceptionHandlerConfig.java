package co.com.bancolombia.api.config;

import co.com.bancolombia.api.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.ViewResolver;
import org.springframework.web.server.WebExceptionHandler;

import java.util.List;

@Configuration
public class GlobalErrorWebExceptionHandlerConfig {

    @Bean
    @Order(-2)
    public WebExceptionHandler globalWebExceptionHandler(GlobalExceptionHandler globalExceptionHandler) {
        return (exchange, ex) -> {
            ServerRequest request = ServerRequest.create(exchange, List.of());
            return globalExceptionHandler.handleError(ex, request)
                    .flatMap(response -> response.writeTo(exchange, new DefaultServerResponseContext()));
        };
    }

    private static final class DefaultServerResponseContext implements ServerResponse.Context {

        @Override
        public List<HttpMessageWriter<?>> messageWriters() {
            return ServerCodecConfigurer.create().getWriters();
        }

        @Override
        public List<ViewResolver> viewResolvers() {
            return List.of();
        }
    }
}