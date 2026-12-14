package NotifyHub.config;

import NotifyHub.security.CustomUserDetailsService;
import NotifyHub.security.JwtAuthenticationFilter;
import NotifyHub.security.JwtService;
import NotifyHub.security.ApiKeyAuthenticationFilter;
import NotifyHub.service.ApiKeyAuthenticationService;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    private final ApiKeyAuthenticationService
            apiKeyAuthenticationService;

    // 1. API Key Security Chain
    @Bean
    @Order(1)
    public SecurityFilterChain apiKeySecurityFilterChain(
            HttpSecurity http) throws Exception {

        ApiKeyAuthenticationFilter apiKeyFilter =
                new ApiKeyAuthenticationFilter(
                        apiKeyAuthenticationService);

        configureCommonSecurity(http);

        http
                .securityMatcher("/api/v1/delivery/**")

                .authorizeHttpRequests(auth -> auth
                        .anyRequest().hasAuthority("API_KEY")
                )

                .addFilterBefore(
                        apiKeyFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // 2. JWT Security Chain
    @Bean
    @Order(2)
    public SecurityFilterChain jwtSecurityFilterChain(
            HttpSecurity http) throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(
                        jwtService, userDetailsService);

        configureCommonSecurity(http);

        http
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/health"
                        ).permitAll()

                        .anyRequest()
                        .hasAnyRole("DEVELOPER", "ADMIN")
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Common configuration for both chains
    private void configureCommonSecurity(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, authException) -> {

                                    response.setStatus(401);
                                    response.setContentType("application/json");

                                    response.getWriter().write(
                                            "{\"status\":401,\"message\":\"Unauthorized\"}"
                                    );
                                })

                        .accessDeniedHandler(
                                (request, response, accessDeniedException) -> {

                                    response.setStatus(403);
                                    response.setContentType("application/json");

                                    response.getWriter().write(
                                            "{\"status\":403,\"message\":\"Access denied\"}"
                                    );
                                })
                )

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable());
    }
}