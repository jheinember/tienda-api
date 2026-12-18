package co.com.tienda.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.net.URI;

@Slf4j
@Component
@Profile({"default", "local"})
public class SwaggerBrowserOpener {

    private final String port;
    private final String swaggerPath;

    public SwaggerBrowserOpener(@Value("${server.port:8080}") String port,
                                @Value("${springdoc.swagger-ui.path:/swagger-ui.html}") String swaggerPath) {
        this.port = port;
        this.swaggerPath = swaggerPath;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void abrirNavegador() {
        String url = "http://localhost:" + port + swaggerPath;

        if (GraphicsEnvironment.isHeadless()) {
            log.info("Entorno sin interfaz gráfica detectado (Docker/servidor). Accede a Swagger UI en: {}", url);
            return;
        }

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            }
            log.info("Swagger UI abierto automáticamente en: {}", url);
        } catch (Throwable t) {
            log.warn("No se pudo abrir el navegador automáticamente. Accede manualmente a: {}", url);
        }
    }
}
