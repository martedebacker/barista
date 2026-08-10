package com.example.baristajob.client;

import com.example.baristajob.dto.request.InputVestigingDTO;
import com.example.baristajob.dto.response.VestigingOverzichtDTO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Standalone reactive WebClient-demo voor de BaristaJob REST API, naar het voorbeeld
 * (RestClientDemo) dat we van school kregen. Draait los van de Spring-context van de
 * webapp zelf: uitvoeren (via ClientRunner) terwijl de app op localhost:8080 draait.
 * <p>
 * In tegenstelling tot het schoolvoorbeeld vraagt onze API een ingelogde sessie
 * (+ CSRF-token) voor alles onder /api/admin/**, dus de demo logt eerst in als admin.
 * De demo maakt en verwijdert enkel haar eigen testvestiging ("Testcafé"/Gent) — de
 * bestaande vestigingen 1/2/3 uit de seeddata worden nooit aangeraakt.
 */
public class RestClientDemo {

    private final String SERVER_URI = "http://localhost:8080";

    private final WebClient webClient = WebClient.builder()
            .baseUrl(SERVER_URI)
            .build();

    public RestClientDemo() throws Exception {
        Sessie sessie = login("admin", "admin123").block();

        System.out.println("\n------- GET ALL -------");
        getAlleVestigingen(sessie)
                .doOnNext(this::printVestigingData)
                .blockLast();

        System.out.println("\n------- GET DUMMY -------");
        getVestiging(sessie, "1")
                .doOnNext(this::printVestigingData)
                .block();

        System.out.println("\n------- INSERT Testcafé -------");
        VestigingOverzichtDTO nieuwe = nieuweVestiging(sessie, "Testcafé", "Gent", 20)
                .doOnNext(this::printVestigingData)
                .block();

        System.out.println("\n------- INSERT Testcafé second time -------");
        nieuweVestiging(sessie, "Testcafé", "Gent", 20)
                .doOnNext(this::printVestigingData)
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty())
                .block();

        System.out.println("\n------- GET ALL -------");
        getAlleVestigingen(sessie)
                .doOnNext(this::printVestigingData)
                .blockLast();

        System.out.println("\n------- DELETE " + nieuwe.id() + " -------");
        verwijderVestiging(sessie, String.valueOf(nieuwe.id()))
                .doOnNext(this::printVestigingData)
                .block();

        System.out.println("\n------- GET ALL -------");
        getAlleVestigingen(sessie)
                .doOnNext(this::printVestigingData)
                .blockLast();

        System.out.println("\n------- GET 9998 -------");
        getVestiging(sessie, "9998")
                .doOnNext(this::printVestigingData)
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty())
                .block();

        System.out.println("\n------- DELETE 9998 -------");
        verwijderVestiging(sessie, "9998")
                .doOnNext(this::printVestigingData)
                .doOnError(e -> System.out.println(e.getMessage()))
                .onErrorResume(e -> Mono.empty())
                .block();
    }

    private Flux<VestigingOverzichtDTO> getAlleVestigingen(Sessie sessie) {
        return webClient.get()
                .uri("/api/vestigingen")
                .header(HttpHeaders.COOKIE, sessie.cookieHeader())
                .retrieve()
                .bodyToFlux(VestigingOverzichtDTO.class);
    }

    private Mono<VestigingOverzichtDTO> getVestiging(Sessie sessie, String id) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/vestigingen/{id}").build(id))
                .header(HttpHeaders.COOKIE, sessie.cookieHeader())
                .retrieve()
                .bodyToMono(VestigingOverzichtDTO.class);
    }

    private Mono<VestigingOverzichtDTO> nieuweVestiging(Sessie sessie, String naam, String stad, int aantalZitplaatsen) {
        InputVestigingDTO dto = new InputVestigingDTO(naam, stad, aantalZitplaatsen);

        return webClient.post()
                .uri("/api/admin/vestigingen")
                .header(HttpHeaders.COOKIE, sessie.cookieHeader())
                .header("X-XSRF-TOKEN", sessie.csrfToken())
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(VestigingOverzichtDTO.class);
    }

    private Mono<VestigingOverzichtDTO> verwijderVestiging(Sessie sessie, String id) {
        return webClient.delete()
                .uri(uriBuilder -> uriBuilder.path("/api/admin/vestigingen/{id}").build(id))
                .header(HttpHeaders.COOKIE, sessie.cookieHeader())
                .header("X-XSRF-TOKEN", sessie.csrfToken())
                .retrieve()
                .bodyToMono(VestigingOverzichtDTO.class);
    }

    private void printVestigingData(VestigingOverzichtDTO v) {
        System.out.printf("ID=%s, Naam=%s, Stad=%s, Zitplaatsen=%d%n",
                v.id(), v.naam(), v.stad(), v.aantalZitplaatsen());
    }

    // --- Sessie: houdt de cookies (XSRF-TOKEN + JSESSIONID) bij tussen de reactieve calls ---

    private record Sessie(Map<String, String> cookies) {
        String cookieHeader() {
            return cookies.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("; "));
        }

        String csrfToken() {
            return cookies.get("XSRF-TOKEN");
        }
    }

    private Mono<Sessie> login(String gebruikersnaam, String wachtwoord) {
        // exchangeToMono() geeft de volledige respons (incl. body) terug; die moet altijd
        // gedraineerd worden (releaseBody()), anders raakt de onderliggende pooled connectie
        // in een vreemde staat.
        return webClient.get().uri("/login")
                .exchangeToMono(response -> response.releaseBody()
                        .thenReturn(naarCookieMap(response.cookies())))
                .flatMap(csrfCookies -> {
                    MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
                    form.add("username", gebruikersnaam);
                    form.add("password", wachtwoord);

                    return webClient.post().uri("/login")
                            .header(HttpHeaders.COOKIE, new Sessie(csrfCookies).cookieHeader())
                            .header("X-XSRF-TOKEN", csrfCookies.get("XSRF-TOKEN"))
                            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                            .body(BodyInserters.fromFormData(form))
                            .exchangeToMono(response -> {
                                Map<String, String> na = new LinkedHashMap<>(csrfCookies);
                                na.putAll(naarCookieMap(response.cookies()));
                                return response.releaseBody().thenReturn(na);
                            });
                })
                // Spring Security verwijdert het CSRF-token bij een geslaagde login (sessie-
                // fixatiebescherming: Set-Cookie XSRF-TOKEN=; Expires=1970...) en genereert pas
                // een nieuwe bij de eerstvolgende aanvraag. Zonder deze extra call zou het
                // token dat we hierboven verzamelden dus net ongeldig gemaakt zijn.
                .flatMap(this::verversCsrfToken);
    }

    private Mono<Sessie> verversCsrfToken(Map<String, String> cookies) {
        return webClient.get().uri("/")
                .header(HttpHeaders.COOKIE, new Sessie(cookies).cookieHeader())
                .exchangeToMono(response -> {
                    Map<String, String> vernieuwd = new LinkedHashMap<>(cookies);
                    vernieuwd.putAll(naarCookieMap(response.cookies()));
                    return response.releaseBody().thenReturn(new Sessie(vernieuwd));
                });
    }

    private static Map<String, String> naarCookieMap(MultiValueMap<String, ResponseCookie> cookies) {
        Map<String, String> result = new LinkedHashMap<>();
        cookies.forEach((naam, lijst) -> {
            if (!lijst.isEmpty()) {
                result.put(naam, lijst.getFirst().getValue());
            }
        });
        return result;
    }
}
