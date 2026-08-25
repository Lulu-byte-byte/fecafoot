package com.mbemnova.fecafoot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configure la securite de l'application :
 * - toutes les routes /api/** exigent d'etre connecte avec un compte Google
 * - les routes necessaires au processus de connexion restent libres d'acces
 * - la deconnexion invalide proprement la session
 * - le frontend Angular (sur une autre origine) est autorise a appeler l'API (CORS)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.frontend-url}")
    private String urlFrontend;

    @Bean
    public SecurityFilterChain chaineDeFiltresDeSecurite(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(sourceConfigurationCors()))
                // L'API est appelee par un frontend Angular separe : pas besoin de protection CSRF classique
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(routes -> routes
                        // Routes necessaires au processus d'authentification lui-meme : toujours accessibles
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        // Documentation Swagger laissee accessible pour faciliter la demonstration de l'API
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Toutes les autres routes de l'API exigent d'etre connecte
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated()
                )
                // Connexion via Google (OAuth2 Authorization Code flow)
                .oauth2Login(oauth2 -> oauth2
                        .defaultSuccessUrl(urlFrontend, true)
                )
                // Deconnexion propre : invalide la session et supprime le cookie
                .logout(logout -> logout
                        .logoutUrl("/api/utilisateur/deconnexion")
                        .logoutSuccessUrl(urlFrontend)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                // Si un appel non authentifie est fait sur l'API, renvoyer un code 401 clair
                // plutot qu'une redirection HTML vers la page de connexion
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                request -> request.getRequestURI().startsWith("/api")
                        )
                );

        return http.build();
    }

    /**
     * Autorise le frontend Angular (adresse configuree via la variable
     * d'environnement FRONTEND_URL) a appeler l'API depuis une autre origine,
     * en envoyant ses cookies de session.
     */
    @Bean
    public CorsConfigurationSource sourceConfigurationCors() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(urlFrontend));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
