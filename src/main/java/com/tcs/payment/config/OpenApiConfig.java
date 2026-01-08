package com.tcs.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.web.client.RestTemplate;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        OpenAPI o = new OpenAPI()
                .components(new Components())
                .info(new Info()
                        .title("Payment Service API")
                        .version("1.0.0")
                        .description("Simple mock payment microservice API")
                        .contact(new Contact().name("TCS Payment Team").email("dev@example.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
        // add local server entry for swagger UI convenience
        o.addServersItem(new Server().url("http://localhost:8082").description("Local server"));
        return o;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
