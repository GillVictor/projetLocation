package isi.sn.gestlocimmeuble.service;


import isi.sn.gestlocimmeuble.entity.UniteLocation;
import isi.sn.gestlocimmeuble.repository.ImmeubleRepository;
import isi.sn.gestlocimmeuble.repository.UniteLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UniteService {
    private final UniteLocationRepository repo;
    private final ImmeubleRepository immeubleRepo;

    public Page<UniteLocation> listDisponibles(Pageable p) {
        return repo.findByStatut(UniteLocation.Statut.DISPONIBLE, p);
    }

    public Page<UniteLocation> listByImmeuble(Long immeubleId, Pageable pageable) {
        return repo.findByImmeubleId(immeubleId, pageable);
    }

    public UniteLocation getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Unité non trouvée"));
    }

    public List<UniteLocation> listDisponiblesAll() {
        return repo.findByStatut(UniteLocation.Statut.DISPONIBLE);
    }

    public List<UniteLocation> getAll() { return repo.findAll(); }

    public UniteLocation get(Long id) { return repo.findById(id).orElseThrow(); }

    public UniteLocation save(Long immeubleId, UniteLocation u) {
        u.setImmeuble(immeubleRepo.findById(immeubleId).orElseThrow());
        if (u.getStatut() == null) u.setStatut(UniteLocation.Statut.DISPONIBLE);
        return repo.save(u);
    }

    public void delete(Long id) { repo.deleteById(id); }

    public Page<UniteLocation> listAll(Pageable pageable) { return repo.findAll(pageable); }

    public Page<UniteLocation> search(Double min, Double max, Integer pieces, String kw, Pageable pageable) {
        String keyword = (kw == null || kw.isBlank()) ? null : kw;
        return repo.searchDisponibles(UniteLocation.Statut.DISPONIBLE.name(), // <- STRING
                min, max, pieces, keyword, pageable);
    }

}


