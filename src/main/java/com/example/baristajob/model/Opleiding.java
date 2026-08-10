package com.example.baristajob.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
@ToString(exclude = "id")
public class Opleiding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    private Long id;

    private String titel;

    private String beschrijving;

    private int duur;

    @ElementCollection
    @CollectionTable(name = "opleiding_datum", joinColumns = @JoinColumn(name = "opleiding_id"))
    @Column(name = "datum")
    private List<LocalDate> datums = new ArrayList<>();

    private int maxAantalDeelnemers;

    public Long getId() {
        return id;
    }

    @ManyToMany
    @JoinTable(
        name = "opleiding_vestiging",
        joinColumns = @JoinColumn(name = "opleiding_id"),
        inverseJoinColumns = @JoinColumn(name = "vestiging_id")
    )
    private List<Vestiging> vestigingen = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "coordinator_id")
    private Barista coordinator;

    public void addVestiging(Vestiging vestiging) {
        vestigingen.add(vestiging);
    }

    public void setCoordinator(Barista coordinator) {
        this.coordinator = coordinator;
    }

    public Opleiding(String titel, String beschrijving, int duur, int maxAantalDeelnemers, List<Vestiging> vestigingen, List<LocalDate> datums, Barista coordinator) {
        this.titel = titel;
        this.beschrijving = beschrijving;
        this.duur = duur;
        this.maxAantalDeelnemers = maxAantalDeelnemers;
        this.vestigingen = vestigingen;
        this.datums = datums;
        this.coordinator = coordinator;
    }
}
