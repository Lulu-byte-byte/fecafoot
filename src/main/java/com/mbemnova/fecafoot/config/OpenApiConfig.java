package com.mbemnova.fecafoot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Personnalise la page de documentation Swagger (/swagger-ui.html)
 * avec une description claire du projet.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentationApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de gestion du tournoi national FECAFOOT")
                        .description("""
                                Outil developpe par MbemNova pour la FECAFOOT : enregistrement des stades
                                et des equipes, programmation des matchs avec verification automatique
                                des conflits de calendrier (stade et equipe), et acces reserve au staff
                                de la federation via une connexion Google.

                                Toutes les routes /api/** exigent d'etre authentifie avec un compte Google.
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("MbemNova")));
    }
}
