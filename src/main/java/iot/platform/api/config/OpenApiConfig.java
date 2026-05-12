package iot.platform.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI weatherApiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("IoT Weather Forecast Microservice")
                .description("Forecast aggregation service consumed by the IoT platform main application")
                .version("v1"));
    }
}
