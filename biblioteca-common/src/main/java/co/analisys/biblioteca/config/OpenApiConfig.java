package co.analisys.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Biblioteca")
                        .description("API REST para gestión de una biblioteca digital con microservicios")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("desarrollo@biblioteca.com")
                                .url("https://biblioteca.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Servidor de Usuarios"),
                        new Server().url("http://localhost:8082").description("Servidor de Catálogo"),
                        new Server().url("http://localhost:8083").description("Servidor de Circulación"),
                        new Server().url("http://localhost:8084").description("Servidor de Notificaciones")
                ));
    }
}
