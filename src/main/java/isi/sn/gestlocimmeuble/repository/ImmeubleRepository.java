package isi.sn.gestlocimmeuble.repository;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImmeubleRepository extends JpaRepository<Immeuble, Long> {
//    Page<Immeuble> findByNomContainingIgnoreCase(String kw, Pageable pageable);
        Page<Immeuble> findByNomContainingIgnoreCaseOrAdresseContainingIgnoreCase(
        String nom, String adresse, Pageable pageable);
}
