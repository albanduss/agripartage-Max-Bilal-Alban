package fr.lns.agripartage.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI agriPartageOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgriPartage API — CUMA du Haut-Limousin")
                        .description("API REST organisée par features métier : exploitations, matériel, réservations, bons de travail, atelier et facturation.")
                        .version("1.0.0")
                        .contact(new Contact().name("Limousin Numérique Services (LNS)")));
    }
}
