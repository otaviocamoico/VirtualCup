
package interdisciplinar.com.interdisciplinar.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        String caminhoEstadios = Paths.get("uploads/estadios")
                .toAbsolutePath()
                .toUri()
                .toString();

        registry.addResourceHandler("/imagens/estadios/**")
                .addResourceLocations(caminhoEstadios);


        String caminhoSelecoes = Paths.get("uploads/selecoes")
                .toAbsolutePath()
                .toUri()
                .toString();

        registry.addResourceHandler("/imagens/selecoes/**")
                .addResourceLocations(caminhoSelecoes);
    }
}
