package com.alexu.cse223.labyrinth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Web settings for the REST API. */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {
    /** Creates web settings for the application. */
    public WebConfiguration() {}

    /*
     * CORS -> Cross-Origin(Connection between more than one origin) Resource Sharing(Sharing data like api).
     * Origin contain Protocol + Host + Port (http://localhost:4200)
     * */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200", "http://127.0.0.1:4200")
                .allowedMethods("GET", "POST", "DELETE");
    }
}
