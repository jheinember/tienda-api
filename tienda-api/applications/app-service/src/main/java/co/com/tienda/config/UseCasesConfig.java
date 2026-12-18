package co.com.tienda.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

/**
 * Así lo hace el scaffold de Bancolombia: los casos de uso NO tienen anotaciones de Spring
 * (el dominio no depende del framework). Esta clase le dice a Spring:
 * "registra como beans todas las clases del paquete usecase cuyo nombre termine en UseCase".
 *
 * Spring luego ve que cada caso de uso pide un gateway en su constructor
 * y le inyecta el adapter que lo implementa.
 */
@Configuration
@ComponentScan(
        basePackages = "co.com.tienda.usecase",
        includeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$"),
        useDefaultFilters = false
)
public class UseCasesConfig {
}
