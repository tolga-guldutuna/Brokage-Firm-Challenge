package com.brokenFirmChallenge.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${BROKERAGE_ADMIN_PASSWORD}") String adminPassword,
            @Value("${BROKERAGE_CUSTOMER_PASSWORD}") String customerPassword) {
        if (adminPassword.isBlank() || customerPassword.isBlank()) {
            throw new IllegalArgumentException("Brokerage account passwords must not be blank");
        }
        InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
        manager.createUser(User.withUsername("admin").password(encoder.encode(adminPassword)).roles("ADMIN").build());
        manager.createUser(User.withUsername("customer").password(encoder.encode(customerPassword)).roles("CUSTOMER").build());
        return manager;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").authenticated()
                        // Ownership of the requested customer is enforced on the controller methods.
                        .requestMatchers(HttpMethod.POST, "/orders/list", "/orders/list-by-status")
                                .hasAnyRole("ADMIN", "CUSTOMER")
                        .anyRequest().hasRole("ADMIN")
                )
                .formLogin(form -> form.defaultSuccessUrl("/swagger-ui/index.html", true))
                .httpBasic(withDefaults());
        return http.build();
    }
}
