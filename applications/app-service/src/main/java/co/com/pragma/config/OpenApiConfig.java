package co.com.pragma.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Franchise Management API")
                        .description("RESTful API for managing franchise networks with reactive programming using Clean Architecture")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Felipe Hernandez")
                                .email("felipe.hernandez@pragma.com.co")
                                .url("https://pragma.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server"),
                        new Server()
                                .url("https://pragma.api.franchise.com")
                                .description("Production Server")
                ));
    }

    @Bean
    public GroupedOpenApi franchiseApi() {
        return GroupedOpenApi.builder()
                .group("franchise-management")
                .packagesToScan("co.co.pragma.api")
                .pathsToMatch("/api/v1/**")
                .build();
    }
}