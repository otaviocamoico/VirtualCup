
package interdisciplinar.com.interdisciplinar.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // =========================================
        // IMAGENS DOS ESTÁDIOS
        // =========================================

        String diretorioEstadios = Paths.get("uploads", "estadios")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        if (!diretorioEstadios.endsWith("/")) {
            diretorioEstadios += "/";
        }

        registry.addResourceHandler("/uploads/estadios/**")
                .addResourceLocations(diretorioEstadios);


        // =========================================
        // ESCUDOS DAS SELEÇÕES
        // =========================================

        String diretorioSelecoes = Paths.get("uploads", "selecoes")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        if (!diretorioSelecoes.endsWith("/")) {
            diretorioSelecoes += "/";
        }

        registry.addResourceHandler("/uploads/selecoes/**")
                .addResourceLocations(diretorioSelecoes);

    }

}
