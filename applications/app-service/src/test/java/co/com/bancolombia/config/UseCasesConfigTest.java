package co.com.bancolombia.config;

import co.com.bancolombia.model.solicitud.gateways.SolicitudPrestamoRepository;
import co.com.bancolombia.model.solicitud.gateways.TipoPrestamoGateway;
import co.com.bancolombia.usecase.solicitud.RegistrarSolicitudUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class UseCasesConfigTest {

    @Test
    void testUseCaseBeansExist() {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.register(TestConfig.class);
        ctx.refresh();

        RegistrarSolicitudUseCase useCase = ctx.getBean(RegistrarSolicitudUseCase.class);
        assertNotNull(useCase);
        ctx.close();
    }

    @Configuration
    @Import(UseCasesConfig.class)
    static class TestConfig {

        @Bean
        public SolicitudPrestamoRepository solicitudPrestamoRepository() {
            return mock(SolicitudPrestamoRepository.class);
        }

        @Bean
        public TipoPrestamoGateway tipoPrestamoGateway() {
            return mock(TipoPrestamoGateway.class);
        }
    }
}
