package br.edu.ufersa.ExporFersa.ExporFersaAPI.shared.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration 
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;
    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint((request, response, authException) ->
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                    )
                    .accessDeniedHandler((request, response, accessDeniedException) ->
                            response.sendError(HttpServletResponse.SC_FORBIDDEN)
                    )
            )
            .authorizeHttpRequests(req -> {
                req.requestMatchers(HttpMethod.POST, "/api/v1/user/login").permitAll();
                req.requestMatchers(HttpMethod.POST, "/api/v1/user").permitAll();
                req.requestMatchers(HttpMethod.GET,"/api/v1/projects").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/projects/mine").authenticated();
                req.requestMatchers(HttpMethod.GET, "/api/v1/projects/{projectId}").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/projects/{projectId}/comments").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/events").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/events/date").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/events/{eventId}").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/events/{eventId}/projects").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/images/**").permitAll();
                req.requestMatchers(HttpMethod.GET, "/api/v1/user").hasRole("ADMIN");
                req.requestMatchers(HttpMethod.GET, "/images/**").permitAll();
                req.anyRequest().authenticated();
            })
            .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class).build();
    }
    @Bean
    public FilterRegistrationBean<SecurityFilter> securityFilterRegistration() {
        FilterRegistrationBean<SecurityFilter> registration =
                new FilterRegistrationBean<>(securityFilter);

        registration.setEnabled(false);

        return registration;
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
