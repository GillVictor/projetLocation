package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Locataire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private String nom;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    private Utilisateur utilisateur;
}

