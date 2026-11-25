package com.geotour.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.uploads.dir:./uploads/destinos}")
    private String directorioUploads;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        var rutaDestinos = Paths.get(directorioUploads).toAbsolutePath().normalize();
        var rutaBase = rutaDestinos.getParent() == null ? rutaDestinos : rutaDestinos.getParent();
        String ubicacion = "file:" + rutaBase + "/";
        log.info("Sirviendo /uploads/** desde {}", ubicacion);
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(ubicacion);
    }
}
