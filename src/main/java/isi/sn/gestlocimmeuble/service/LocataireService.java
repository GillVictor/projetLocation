package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.Locataire;
import isi.sn.gestlocimmeuble.entity.UniteLocation;
import isi.sn.gestlocimmeuble.entity.Utilisateur;
import isi.sn.gestlocimmeuble.repository.LocataireRepository;
import isi.sn.gestlocimmeuble.repository.UniteLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class LocataireService {
    private final LocataireRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final UniteLocationRepository loca;


    public Page<UniteLocation> search(Double min, Double max, Integer pieces, String kw, Pageable pageable) {
        String keyword = (kw == null || kw.isBlank()) ? null : kw; // pas de '%'
        return loca.searchDisponibles(UniteLocation.Statut.DISPONIBLE.name(), // <- STRING
                min, max, pieces, keyword, pageable);
    }

    public Locataire register(String nom, String email, String username, String rawPassword){
        if (repo.existsByEmail(email)) throw new IllegalArgumentException("Email déjà utilisé");
        Utilisateur u = new Utilisateur();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(Utilisateur.Role.valueOf("LOCATAIRE"));

        Locataire l = Locataire.builder()
                .nom(nom).email(email).utilisateur(u).build();
        return repo.save(l);
    }

    public Locataire getCurrent(){
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return repo.findByUtilisateur_Username(username).orElseThrow();
    }

    // CRUD simples si besoin
    public java.util.List<Locataire> getAll(){ return repo.findAll(); }
    public Locataire get(Long id){ return repo.findById(id).orElseThrow(); }
    public void delete(Long id){ repo.deleteById(id); }
}
