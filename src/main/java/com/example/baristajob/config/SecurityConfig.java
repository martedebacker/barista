package com.example.baristajob.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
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
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/opleiding/nieuw", "/vestiging/nieuw", "/shift/nieuw").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/opleiding", "/vestiging", "/shift", "/barista").hasRole("ADMIN")
                        .requestMatchers("/barista/me", "/barista/me/**").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/opleiding/*/inschrijven").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/shift/*/baristas", "/shift/*/baristas/*/verwijderen").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.GET, "/", "/vestiging", "/vestiging/*", "/opleiding", "/opleiding/*").permitAll()
                        .requestMatchers("/barista", "/barista/**").hasRole("ADMIN")
                        .anyRequest().hasRole("BARISTA")
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
