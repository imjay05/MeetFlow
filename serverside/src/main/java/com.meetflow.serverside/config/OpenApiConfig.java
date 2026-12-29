package com.meetflow.serverside.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI meetFlowOpenAPI() {
        return new OpenAPI().info(new Info().title("MeetFlow API")
                                            .version("1.0")
                                            .description(
                                                   "Login first with POST /api/auth/login (cookie session). "
                                                   + "Write calls also need the X-XSRF-TOKEN header, "
                                                   + "so use the React app, curl or Postman for POST/PUT/PATCH/DELETE."
                                            ));
    }
}
