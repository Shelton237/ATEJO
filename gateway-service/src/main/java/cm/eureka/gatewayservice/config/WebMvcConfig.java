package cm.eureka.gatewayservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Configuration
public class WebMvcConfig implements WebFluxConfigurer {

    @Bean
    public WebFluxConfigurer corsConfigurer() {
        return new WebFluxConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // Map to all paths (adapt if needed)
                        .allowedOrigins("*") // Replace with your Nuxt.js origin
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Common HTTP methods
                        .allowedHeaders("Content-Type", "Authorization", "X-Requested-With", "Accept") // Common headers
                        .allowCredentials(true); // Enable cookies (if necessary)
            }
        };
    }
}