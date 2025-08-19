package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Paiement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private LocalDate dateEcheance;       // ex: 2025-09-01 pour le mois de sept.

    private LocalDate datePaiement;   // NULL => non payé

    @NonNull
    private Double montant;

    @Enumerated(EnumType.STRING)
    private Statut statut;                 // NULL, PAYE, EN_RETARD

    @ManyToOne
    private Contrat contrat;

    public enum Statut { PAYE, EN_RETARD }

    /** Règle:
     *  - si payé => PAYE
     *  - sinon si aujourd'hui > dateEcheance => EN_RETARD
     *  - sinon => NULL (ni stocké, ni affiché comme statut; l’UI dira “À payer”)
     */
    @PrePersist @PreUpdate
    void computeStatut() {
        if (datePaiement != null) { statut = Statut.PAYE; return; }
        statut = LocalDate.now().isAfter(dateEcheance) ? Statut.EN_RETARD : null;
    }
}
