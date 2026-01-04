package be.kdg.ip3.arc.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity()
public class SecurityConfig {
    @Value("${cors.allowed-origins}")
    private String[] allowedOrigins;

    @Value("${cors.allowed-origin-patterns:}")
    private String[] allowedOriginPatterns;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - Static Resources
                        .requestMatchers(HttpMethod.GET, "/videos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/static/**").permitAll()
                        
                        // Public endpoints - Health and Monitoring
                        .requestMatchers(HttpMethod.GET, "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/metrics/**").hasRole("admin")
                        .requestMatchers(HttpMethod.GET, "/actuator/prometheus").hasRole("admin")

                        // Public endpoints - Swagger
                        .requestMatchers(HttpMethod.GET, "/swagger-ui/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api-docs/**").permitAll()
                        
                        // Public endpoints - Games
                        .requestMatchers(HttpMethod.GET, "/api/games/available").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/games/**").permitAll()

                        // Public endpoints - Game Instances (for external adapter)
                        .requestMatchers(HttpMethod.POST, "/api/game-instances").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/game-instances/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/game-instances/**").permitAll()

                        // Public endpoints - Achievements (for external adapter)
                        .requestMatchers(HttpMethod.POST, "/api/achievements/unlock").permitAll()

                        // Player endpoints - require 'player' role
                        .requestMatchers(HttpMethod.GET, "/api/profile/**").hasRole("player")
                        .requestMatchers(HttpMethod.PUT, "/api/profile/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/friends/**").hasRole("player")
                        .requestMatchers(HttpMethod.GET, "/api/lobby/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/lobby/**").hasRole("player")
                        .requestMatchers(HttpMethod.PUT, "/api/lobby/**").hasRole("player")
                        .requestMatchers(HttpMethod.DELETE, "/api/lobby/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/games/*/play").hasRole("player")
                        .requestMatchers(HttpMethod.GET, "/api/achievements/**").hasRole("player")
                        .requestMatchers(HttpMethod.GET, "/api/statistics/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/notifications/preferences").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/chat/**").hasRole("player")

                        // Shop endpoints - require 'player' role
                        .requestMatchers(HttpMethod.GET, "/api/shop/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/shop/**").hasRole("player")

                        // Achievement Store endpoints - require 'player' role
                        .requestMatchers(HttpMethod.POST, "/api/achievement-store/admin/**").hasRole("admin")
                        .requestMatchers(HttpMethod.GET, "/api/achievement-store/customization/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/achievement-store/**").hasRole("player")
                        .requestMatchers(HttpMethod.POST, "/api/achievement-store/**").hasRole("player")

                        // Stripe webhook - public (validated via signature)
                        .requestMatchers(HttpMethod.POST, "/api/webhooks/stripe").permitAll()

                        // Admin endpoints - require 'admin' role
                        .requestMatchers(HttpMethod.GET, "/api/admin/**").hasRole("admin")
                        .requestMatchers(HttpMethod.POST, "/api/admin/**").hasRole("admin")
                        .requestMatchers(HttpMethod.PUT, "/api/admin/**").hasRole("admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/admin/**").hasRole("admin")
                        .requestMatchers(HttpMethod.GET, "/api/analytics/**").hasRole("admin")
                        .requestMatchers(HttpMethod.POST, "/api/games/register").permitAll()

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null) {
                return List.of();
            }

            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            if (roles == null) {
                return List.of();
            }

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());
        });
        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        if (allowedOriginPatterns != null && allowedOriginPatterns.length > 0 &&
                !allowedOriginPatterns[0].isEmpty()) {
            List<String> patterns = Arrays.stream(allowedOriginPatterns)
                    .filter(pattern -> pattern != null && !pattern.isBlank())
                    .toList();
            if (!patterns.isEmpty()) {
                configuration.setAllowedOriginPatterns(patterns);
            }
        } else {
            List<String> origins = Arrays.stream(allowedOrigins)
                    .filter(origin -> origin != null && !origin.isBlank() && !"*".equals(origin))
                    .toList();
            if (!origins.isEmpty()) {
                configuration.setAllowedOrigins(origins);
            }
        }
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
