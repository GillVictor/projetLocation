package isi.sn.gestlocimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    @NonNull
    private String username;

    @NonNull
    private String password; // hashé

    @Enumerated(EnumType.STRING)
    private Role role;
    public enum Role { ADMIN, PROPRIETAIRE, LOCATAIRE }
}

