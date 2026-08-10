package com.example.baristajob.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(exclude = "id")
@ToString(exclude = "id")
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    private Long id;

    private LocalDate datum;

    private LocalTime startUur;

    private LocalTime eindUur;

    private String rol;

    @ManyToOne
    @JoinColumn(name = "stad_id")
    private Vestiging stad;

    @ManyToOne
    @JoinColumn(name = "barista_id")
    private Barista barista;

    public Long getId() {
        return id;
    }

    public void setStad(Vestiging stad) {
        this.stad = stad;
    }

    public void setBarista(Barista barista) {
        this.barista = barista;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public void setStartUur(LocalTime startUur) {
        this.startUur = startUur;
    }

    public void setEindUur(LocalTime eindUur) {
        this.eindUur = eindUur;
    }

    public Shift(Vestiging vestiging, LocalDate datum, LocalTime startUur, LocalTime eindUur, String rol) {
        this.stad = vestiging;
        this.datum = datum;
        this.startUur = startUur;
        this.eindUur = eindUur;
        this.rol = rol;
    }
}
