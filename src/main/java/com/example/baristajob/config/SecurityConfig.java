package com.example.baristajob.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.LinkedHashMap;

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
                        // Publiek, zonder login
                        .requestMatchers("/login", "/css/**").permitAll()
                        // Spring Boot's interne foutafhandeling (na response.sendError(...)) doet een
                        // ERROR-dispatch naar /error, die ook door dit filter loopt. Zonder permitAll
                        // hier werd elke fout voor een niet-ingelogde gebruiker een login-redirect
                        // in plaats van de eigenlijke foutpagina (bv. 404/409).
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/vestiging", "/vestiging/*", "/opleiding", "/opleiding/*", "/barista/{id:[0-9]+}").permitAll()

                        // Alles onder /admin is uitsluitend voor de rol ADMIN. Dit is een eigen,
                        // niet-overlappende prefix: in tegenstelling tot de vorige opzet (waar een
                        // brede "permitAll" op /opleiding/* per ongeluk vóór de admin-only regel voor
                        // /opleiding/nieuw kon komen te staan) kan de volgorde van de regels hieronder
                        // nooit meer een admin-endpoint per ongeluk openzetten.
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Zelfbediening voor ingelogde baristas (inclusief admins, want ROLE_ADMIN impliceert ROLE_BARISTA)
                        .requestMatchers("/barista/me", "/barista/me/**").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/opleiding/*/inschrijven").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.GET, "/shift").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/shift/*/inschrijven", "/shift/*/uitschrijven").hasRole("BARISTA")

                        // REST API, JSON-variant van bovenstaande regels, zelfde sessie-login.
                        // Publiek, zonder login
                        .requestMatchers(HttpMethod.GET, "/api/vestigingen", "/api/vestigingen/*",
                                "/api/opleidingen", "/api/opleidingen/*", "/api/baristas/{id:[0-9]+}").permitAll()

                        // Eigen, niet-overlappende prefix voor admin-only API-routes (zelfde principe als /admin/**)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Zelfbediening voor ingelogde baristas
                        .requestMatchers("/api/baristas/me", "/api/baristas/me/**").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/api/opleidingen/*/inschrijven").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.GET, "/api/shiften/mijn").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.POST, "/api/shiften/*/inschrijven").hasRole("BARISTA")
                        .requestMatchers(HttpMethod.DELETE, "/api/shiften/*/inschrijven").hasRole("BARISTA")

                        // Alles wat hierboven niet expliciet vermeld staat, wordt geweigerd.
                        .anyRequest().denyAll()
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
                )

                // Cookie-gebaseerd CSRF-token (i.p.v. enkel in de sessie) zodat JSON/API-clients
                // (JS-frontend, Postman) het token kunnen uitlezen en meesturen als X-XSRF-TOKEN header.
                // De "plain" request handler (i.p.v. de standaard BREACH-beschermde Xor-variant) is
                // vereist zodat de rauwe cookiewaarde rechtstreeks als header teruggestuurd kan worden.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))

                // Niet-ingelogde bezoekers van /api/** krijgen een 401 (JSON-client), de rest
                // wordt zoals voorheen naar de loginpagina omgeleid (browser-navigatie).
                .exceptionHandling(handling -> handling.authenticationEntryPoint(apiAwareEntryPoint()));

        return http.build();
    }

    private DelegatingAuthenticationEntryPoint apiAwareEntryPoint() {
        RequestMatcher apiMatcher = PathPatternRequestMatcher.pathPattern("/api/**");
        LinkedHashMap<RequestMatcher, org.springframework.security.web.AuthenticationEntryPoint> matchers = new LinkedHashMap<>();
        matchers.put(apiMatcher, new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));

        DelegatingAuthenticationEntryPoint entryPoint = new DelegatingAuthenticationEntryPoint(matchers);
        entryPoint.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"));
        return entryPoint;
    }
}
