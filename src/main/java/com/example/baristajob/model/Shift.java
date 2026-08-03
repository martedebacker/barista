package com.example.baristajob.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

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

    private int maxAantalBaristas;

    @ManyToOne
    @JoinColumn(name = "stad_id")
    private Vestiging stad;

    @ManyToMany(mappedBy = "shifts")
    private List<Barista> baristas = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setStad(Vestiging stad) {
        this.stad = stad;
    }

    public Shift(Vestiging vestiging, LocalDate datum, LocalTime beginUur, LocalTime eindUur, String rol, int maxAantalBaristas){
        this.stad = vestiging;
        this.datum = datum;
        this.startUur = beginUur;
        this.eindUur = eindUur;
        this.rol = rol;
        this.maxAantalBaristas = maxAantalBaristas;
    }
}
