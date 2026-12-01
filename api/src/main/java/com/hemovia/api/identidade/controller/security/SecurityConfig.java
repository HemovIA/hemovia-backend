package com.hemovia.api.identidade.controller.security;

import com.hemovia.api.doacao.controller.DonationChatController;
import com.hemovia.api.identidade.service.port.output.AccessTokenIssuer;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.compartilhado.controller.config.ApiPrefixConfiguration;
import com.hemovia.api.compartilhado.service.config.HemoviaProperties;
import com.hemovia.api.compartilhado.controller.handler.SecurityErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/*
Regras de segurança da API: sessão por cookie HttpOnly, proteção CSRF, CORS com origens explícitas
e papéis por rota. Nenhuma rota de negócio é pública.
*/
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Rotas de autenticação, já com o prefixo da API
    private static final String AUTH = ApiPrefixConfiguration.PREFIXO + "/auth";
    private static final String LOGIN = AUTH + "/login";
    private static final String TELEMETRY = ApiPrefixConfiguration.PREFIXO + "/telemetry";
    private static final String BLOOD_CENTERS = ApiPrefixConfiguration.PREFIXO + "/blood-centers";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AccessTokenIssuer accessTokens,
                                                   SecurityErrorHandler errorHandler) throws Exception {
        // O filtro é criado aqui, e não como @Component, para o Spring não registrá-lo uma segunda vez fora da cadeia
        JwtCookieAuthenticationFilter cookieFilter = new JwtCookieAuthenticationFilter(accessTokens);
        http
            // O token CSRF vai num cookie legível pelo JavaScript, que o devolve no header X-XSRF-TOKEN
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers(LOGIN, TELEMETRY))
            .cors(cors -> { })
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(handling -> handling.authenticationEntryPoint(errorHandler).accessDeniedHandler(errorHandler))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**", "/readyz", "/livez", "/error", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.GET, AUTH + "/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, LOGIN, AUTH + "/refresh", AUTH + "/register", AUTH + "/register/confirm").permitAll()
                .requestMatchers(AUTH + "/**").authenticated()
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + DonationChatController.MESSAGES_PATH).hasRole(Role.DOADOR.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/requests").hasRole(Role.HOSPITAL.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/requests/*/allocate").hasRole(Role.HEMOCENTRO.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/requests/*/cancel").hasRole(Role.HOSPITAL.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/route-graph/nodes", ApiPrefixConfiguration.PREFIXO + "/route-graph/edges").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/routes/calculate").hasRole(Role.HEMOCENTRO.name())
                .requestMatchers(ApiPrefixConfiguration.PREFIXO + "/trips/planning/**").hasRole(Role.HEMOCENTRO.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/trips").hasRole(Role.HEMOCENTRO.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/trips/*/stops/*/complete",
                        ApiPrefixConfiguration.PREFIXO + "/trips/*/return").hasRole(Role.TRANSPORTADOR.name())
                .requestMatchers(ApiPrefixConfiguration.PREFIXO + "/trips", ApiPrefixConfiguration.PREFIXO + "/trips/**")
                        .hasAnyRole(Role.HEMOCENTRO.name(), Role.TRANSPORTADOR.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/transports/start").hasRole(Role.HEMOCENTRO.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/transports/*/complete").hasRole(Role.HOSPITAL.name())
                .requestMatchers(HttpMethod.POST, ApiPrefixConfiguration.PREFIXO + "/vehicles").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.POST, BLOOD_CENTERS).hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.GET, ApiPrefixConfiguration.PREFIXO + "/hospitals", ApiPrefixConfiguration.PREFIXO + "/hospitals/*").hasAnyRole(Role.ADMIN.name(), Role.HEMOCENTRO.name(), Role.HOSPITAL.name())
                .requestMatchers(HttpMethod.GET, ApiPrefixConfiguration.PREFIXO + "/statistics/**").hasAnyRole(Role.ADMIN.name(), Role.HEMOCENTRO.name())
                .requestMatchers(HttpMethod.PUT, BLOOD_CENTERS + "/*").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, BLOOD_CENTERS + "/*").hasRole(Role.ADMIN.name())
                .requestMatchers(ApiPrefixConfiguration.PREFIXO + "/donors", ApiPrefixConfiguration.PREFIXO + "/donors/**").hasAnyRole(Role.ADMIN.name(), Role.HEMOCENTRO.name())
                .requestMatchers(ApiPrefixConfiguration.PREFIXO + "/users/**").hasRole(Role.ADMIN.name())
                // Usuário sem papel não tem nenhuma autoridade, então cai aqui em 403
                .anyRequest().hasAnyRole(Role.ADMIN.name(), Role.HEMOCENTRO.name(), Role.HOSPITAL.name(), Role.TRANSPORTADOR.name()))
            .addFilterBefore(cookieFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // CORS com credenciais exige origens explícitas; o curinga "*" não funciona junto com cookies
    @Bean
    public CorsConfigurationSource corsConfigurationSource(HemoviaProperties properties) {
        List<String> origins = Arrays.stream(properties.security().corsAllowedOrigins().split(","))
                .map(String::trim).filter(origin -> !origin.isEmpty()).toList();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN", "Accept"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
