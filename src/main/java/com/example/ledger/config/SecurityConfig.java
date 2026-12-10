package com.example.ledger.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final int REMEMBER_ME_SECONDS = 14 * 24 * 60 * 60;

    /**
     * The secret that signs the remember-me cookie. The default is only fine on your own computer:
     * anyone who knows the key can forge a login cookie, so set LEDGER_SECURITY_REMEMBER_ME_KEY (or the
     * property ledger.security.remember-me-key) to a long random value anywhere else.
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserDetailsService userDetailsService,
            @Value("${ledger.security.remember-me-key:dev-only-key-change-in-production}") String rememberMeKey)
            throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/language").permitAll()
                        // Bootstrap CSS must load on the login page, before anyone is logged in.
                        .requestMatchers("/webjars/**").permitAll()
                        // Dev-only H2 console; it has its own login and only accepts local connections.
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .rememberMe(remember -> remember
                        .key(rememberMeKey)
                        .userDetailsService(userDetailsService)
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(REMEMBER_ME_SECONDS))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
