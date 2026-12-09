package io.github.dwchambers91.goals;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// cors settings for the whole api in one place instead of CrossOrigin on every controller
// cors is enforced by the browser not the server
// these settings just tell the browser which other websites are allowed to read our responses
// powershell and curl ignore cors completely thats why they always worked
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    // Value reads app.cors.allowed-origins from application.properties
    // a comma separated value turns into an array automatically
    public WebConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    // only paths under /api get cors headers
    // allowedMethods replaces springs defaults (GET HEAD POST) so i list everything angular needs
    // PUT and DELETE are not simple requests so the browser sends an OPTIONS preflight first
    // spring answers the preflight automatically based on these settings
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}