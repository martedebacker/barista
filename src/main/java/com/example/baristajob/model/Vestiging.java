package com.example.baristajob.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
@ToString(exclude = "id")
public class Vestiging {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    private Long id;

    private String naam;

    private String stad;

    private int aantalZitplaatsen;

    private int aantalActieveBaristas;

    public Long getId() {
        return id;
    }

    public Vestiging (String name, String stad, int aantalZitplaatsen, int aantalActieveBaristas){
        this.naam = name;
        this.stad = stad;
        this.aantalZitplaatsen = aantalZitplaatsen;
        this.aantalActieveBaristas = aantalActieveBaristas;
    }
}
