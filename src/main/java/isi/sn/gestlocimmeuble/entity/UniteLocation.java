package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UniteLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private String numero;

    private int pieces;

    private double surface;

    @NonNull
    private Double loyer;

    @Enumerated(EnumType.STRING)
    private Statut statut; // DISPONIBLE, OCCUPE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "immeuble_id")
    private Immeuble immeuble;


    public enum Statut { DISPONIBLE, OCCUPE }
}

