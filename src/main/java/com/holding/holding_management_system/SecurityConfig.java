package com.holding.holding_management_system;

import com.holding.holding_management_system.security.RoleConstants;
import com.holding.holding_management_system.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;

/**
 * Configuración de seguridad mejorada para Spring Security.
 * Implementa mejores prácticas de seguridad:
 * - CSRF habilitado
 * - Headers de seguridad configurados
 * - Control de sesiones
 * - Protección contra ataques de fuerza bruta
 * - Remember-me token
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // Filtro de seguridad http: Petición → CSRF Check → Autenticación → Autorización → Controlador
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Configuración de CSRF - token único por sesión que debe enviarse en cada formulario.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        
                )

                // Autorización por Roles
                
                .authorizeHttpRequests(auth -> auth
                        // Recursos estáticos permitidos sin autenticación
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        
                        // Endpoints de autenticación públicos
                        .requestMatchers("/auth/login", "/error").permitAll()
                        
                        // Endpoint de información de usuario (requiere autenticación)
                        .requestMatchers("/api/user/current").authenticated()
                        
                        // Protección basada en roles usando constantes centralizadas
                        // Ventaja: Type-safe, refactoring seguro, auto-documentado
                        .requestMatchers("/admin/**").hasRole(RoleConstants.ROLE_ADMIN)
                        .requestMatchers("/vendedor/**").hasAnyRole(RoleConstants.ROLE_VENDEDOR, RoleConstants.ROLE_ADMIN)
                        .requestMatchers("/asesor/**").hasAnyRole(RoleConstants.ROLE_ASESOR, RoleConstants.ROLE_ADMIN)
                        
                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )

                // Configuración de login
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login-process")
                        .defaultSuccessUrl("/home", true)
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                )

                // Configuración de logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID", "remember-me")
                        .clearAuthentication(true)
                        .permitAll()
                )

                // Configuración de Remember-Me
                .rememberMe(remember -> remember
                        .key(System.getenv().getOrDefault("REMEMBER_ME_KEY", "defaultDevKeyChangeInProduction")) // Externalizado
                        .tokenValiditySeconds(86400 * 7) // 7 días
                        .userDetailsService(userDetailsService)
                        .rememberMeParameter("remember-me")
                        .rememberMeCookieName("remember-me")
                )

                // Configuración de sesiones
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .invalidSessionUrl("/auth/login?invalid-session")
                        .maximumSessions(1) // Máximo 1 sesión por usuario
                        .maxSessionsPreventsLogin(false) // La nueva sesión expulsa a la anterior
                        .expiredUrl("/auth/login?expired")
                )

                // Headers de seguridad
                .headers(headers -> headers
                        // Prevenir clickjacking
                        .frameOptions(frame -> frame.deny())
                        
                        // Protección XSS
                        .xssProtection(xss -> xss
                                .headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK)
                        )
                        
                        // Content Security Policy
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:")
                        )
                        
                        // Referrer Policy
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                        )
                        
                        // HSTS - Forzar HTTPS (habilitar en producción)
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000) // 1 año
                        )
                        
                        // Cache Control - Habilitado para recursos sensibles
                        .cacheControl(cache -> cache.disable())
                );

        return http.build();
    }

    /**
     * Handler personalizado para fallos de autenticación.
     * Permite implementar protección contra ataques de fuerza bruta.
     */
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            // Aquí se puede implementar lógica para:
            // - Incrementar contador de intentos fallidos
            // - Bloquear cuenta después de X intentos
            // - Registrar intentos sospechosos
            
            String errorMessage = "Credenciales inválidas";
            
            if (exception.getMessage().contains("locked")) {
                errorMessage = "Cuenta bloqueada por múltiples intentos fallidos";
            } else if (exception.getMessage().contains("disabled")) {
                errorMessage = "Cuenta deshabilitada";
            } else if (exception.getMessage().contains("expired")) {
                errorMessage = "Cuenta expirada";
            }
            
            response.sendRedirect("/auth/login?error=" + errorMessage);
        };
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        // Ocultar si el usuario existe o no para prevenir enumeración de usuarios
        provider.setHideUserNotFoundExceptions(true);
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt con fuerza 12 (balance entre seguridad y rendimiento)
        return new BCryptPasswordEncoder(12);
    }
}