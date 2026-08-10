package com.example.baristajob.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
@ToString(exclude = "id")
public class Barista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    private Long id;

    private String voornaam;

    private String achternaam;

    @ManyToOne
    @JoinColumn(name = "vestiging_id")
    private Vestiging vestiging; // stad nodig

    private LocalDate geboortedatum;

    private String email;

    private String studentennummer;

    private boolean actief;

    @Column(unique = true, nullable = false)
    private String gebruikersnaam;

    @Column(nullable = false)
    private String wachtwoord;

    @Enumerated(EnumType.STRING)
    private Rol rol = Rol.BARISTA;

    private boolean administratiefGeblokkeerd = false;

    private LocalDateTime createdDateTime = LocalDateTime.now();

    @ManyToMany
    @JoinTable(
        name = "barista_opleiding",
        joinColumns = @JoinColumn(name = "barista_id"),
        inverseJoinColumns = @JoinColumn(name = "opleiding_id")
    )
    private List<Opleiding> opleidingen = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setVestiging(Vestiging vestiging) {
        this.vestiging = vestiging;
    }

    public void setVoornaam(String voornaam) {
        this.voornaam = voornaam;
    }

    public void setAchternaam(String achternaam) {
        this.achternaam = achternaam;
    }

    public void setGeboortedatum(LocalDate geboortedatum) {
        this.geboortedatum = geboortedatum;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setStudentennummer(String studentennummer) {
        this.studentennummer = studentennummer;
    }

    public void setActief(boolean actief) {
        this.actief = actief;
    }

    public void setWachtwoord(String wachtwoord) {
        this.wachtwoord = wachtwoord;
    }

    public void setGebruikersnaam(String gebruikersnaam) {
        this.gebruikersnaam = gebruikersnaam;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public void setAdministratiefGeblokkeerd(boolean administratiefGeblokkeerd) {
        this.administratiefGeblokkeerd = administratiefGeblokkeerd;
    }

    public Barista(String voornaam, String achternaam, Vestiging vestiging, LocalDate geboortedatum,
                    String email, String studentennummer, boolean actief,
                    String gebruikersnaam, String wachtwoord, Rol rol) {
        this.voornaam = voornaam;
        this.achternaam = achternaam;
        this.vestiging = vestiging;
        this.geboortedatum = geboortedatum;
        this.email = email;
        this.studentennummer = studentennummer;
        this.actief = actief;
        this.gebruikersnaam = gebruikersnaam;
        this.wachtwoord = wachtwoord;
        this.rol = rol != null ? rol : Rol.BARISTA;
    }
}
