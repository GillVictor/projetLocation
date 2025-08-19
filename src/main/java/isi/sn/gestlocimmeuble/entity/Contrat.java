package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contrat {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private LocalDate dateDebut;

    @NonNull
    private LocalDate dateFin;

    @NotNull
    private Double montantMensuel;

    @ManyToOne(optional = false) private UniteLocation unite;
    @ManyToOne(optional = false) private Locataire locataire;
}

