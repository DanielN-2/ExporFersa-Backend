package br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ImageConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/v1/images/**").addResourceLocations("file:images/");

        Path imagePath = Paths.get("images").toAbsolutePath();
        registry.addResourceHandler("/images/**").addResourceLocations(imagePath.toUri().toString());
    }

}
