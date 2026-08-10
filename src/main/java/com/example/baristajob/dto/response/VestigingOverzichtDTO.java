package com.example.baristajob.dto.response;

public record VestigingOverzichtDTO(
        Long id,
        String naam,
        String stad,
        int aantalZitplaatsen,
        int aantalActieveBaristas
) {
}
