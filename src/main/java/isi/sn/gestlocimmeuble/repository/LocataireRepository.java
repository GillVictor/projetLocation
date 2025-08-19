package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Locataire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocataireRepository extends JpaRepository<Locataire, Long> {
    boolean existsByEmail(String email);
    Optional<Locataire> findByUtilisateur_Username(String username);
}
