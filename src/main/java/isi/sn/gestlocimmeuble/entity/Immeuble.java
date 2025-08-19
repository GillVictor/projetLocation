package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Immeuble {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private long id;

    @Column
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Column
    @NotBlank(message = "L'addresse est obligatoire")
    private String adresse;

    @Column
    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    @Column
    @Size(max = 255, message = "Les équipements ne doivent pas dépasser 255 caractères")
    private String equipements;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id", nullable = true)
    private Utilisateur proprietaire;

    @OneToMany(mappedBy = "immeuble", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<UniteLocation> unites = new ArrayList<>();
}
