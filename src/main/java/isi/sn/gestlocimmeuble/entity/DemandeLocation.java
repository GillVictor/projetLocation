package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DemandeLocation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) private Locataire locataire;
    @ManyToOne(optional = false) private UniteLocation unite;

    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    private Statut statut;

    private String message;

    public enum Statut { EN_ATTENTE, ACCEPTEE, REFUSEE }
}
