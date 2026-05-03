package com.krishi.config;

import com.krishi.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        return username -> {
            var user = userService.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            String storedPassword = normalizeStoredPassword(user.getPassword());
            String roleName = user.getRole() != null ? user.getRole().name() : "FARMER";
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password(storedPassword)
                    .roles(roleName)
                    .build();
        };
    }

    private String normalizeStoredPassword(String storedPassword) {
        if (storedPassword == null || storedPassword.isBlank()) {
            throw new UsernameNotFoundException("Invalid credentials");
        }
        if (storedPassword.startsWith("{")) {
            return storedPassword;
        }
        // Backward compatibility:
        // - old bcrypt values may be stored without {bcrypt} prefix
        // - very old records may be plain text
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return "{bcrypt}" + storedPassword;
        }
        return "{noop}" + storedPassword;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/", "/login", "/login.html", "/register", "/register.html", "/favicon.ico", "/styles.css", "/script.js", "/css/**", "/js/**", "/images/**", "/api/auth/**", "/api/market/**", "/api/news/**", "/api/advisory/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/marketplace/sell/**").hasRole("FARMER")
                .requestMatchers("/api/marketplace/buy/**").hasRole("BUYER")
                .requestMatchers("/api/verification/**").authenticated()
                .requestMatchers("/api/user/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/perform_login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login.html?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .permitAll()
            );

        return http.build();
    }
}