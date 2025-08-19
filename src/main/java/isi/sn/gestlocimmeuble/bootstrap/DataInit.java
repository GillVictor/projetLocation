package isi.sn.gestlocimmeuble.bootstrap;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import isi.sn.gestlocimmeuble.entity.Utilisateur;
import isi.sn.gestlocimmeuble.repository.ImmeubleRepository;
import isi.sn.gestlocimmeuble.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInit implements CommandLineRunner {

    private final UtilisateurRepository users;
    private final ImmeubleRepository immeubles;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            users.save(Utilisateur.builder()
                    .username("admin")
                    .password(encoder.encode("admin"))
                    .role(Utilisateur.Role.ADMIN)
                    .build());

            users.save(Utilisateur.builder()
                    .username("owner")
                    .password(encoder.encode("owner"))
                    .role(Utilisateur.Role.PROPRIETAIRE)
                    .build());
        }

        if (immeubles.count() == 0) {
            immeubles.save(Immeuble.builder()
                    .nom("Résidence Alpha")
                    .adresse("Dakar Plateau")
                    .description("Proche mer")
                    .equipements("Ascenseur, Parking")
                    .build());
        }
    }
}
