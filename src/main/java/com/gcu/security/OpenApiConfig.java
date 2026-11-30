package com.gcu.security;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig
{
    private static final String BASIC_AUTH = "basicAuth";

    // adds the Authorize button to swagger so it can send basic credentials
    @Bean
    public OpenAPI openAPI()
    {
        return new OpenAPI()
            .info(new Info().title("Album API").version("1.0"))
            .components(new Components().addSecuritySchemes(BASIC_AUTH,
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
            .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
