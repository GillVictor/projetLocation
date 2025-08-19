package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import isi.sn.gestlocimmeuble.entity.Utilisateur;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);
    List<Utilisateur> findByRole(Utilisateur.Role role);
    long countByRole(Utilisateur.Role role);
}
