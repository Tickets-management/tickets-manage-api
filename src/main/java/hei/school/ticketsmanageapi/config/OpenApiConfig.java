package hei.school.ticketsmanageapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Description de l'API pour la spec OpenAPI générée par springdoc ({@code /v3/api-docs})
 * et l'interface Swagger UI ({@code /swagger-ui.html}).
 */
@Configuration
public class OpenApiConfig {
    private static final String BEARER = "bearerAuth";

    @Bean
    OpenAPI ticketsManageOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tickets Manage API")
                        .version("2.0")
                        .description("""
                                API REST de gestion de billetterie événementielle : événements, billets, \
                                réservations, ventes et utilisateurs.

                                **Authentification** : `POST /users/login` renvoie un jeton JWT ; cliquer sur \
                                *Authorize* et le coller pour appeler les routes protégées.
                                Consultation du catalogue : publique. Réservations et profil : utilisateur connecté. \
                                Création, modification et suppression : rôle ADMIN.""")
                        .license(new License().name("Projet de portfolio")))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
