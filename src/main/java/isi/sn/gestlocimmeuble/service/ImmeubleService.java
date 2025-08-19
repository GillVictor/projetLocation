package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.Immeuble;
import isi.sn.gestlocimmeuble.repository.ImmeubleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImmeubleService {

    private final ImmeubleRepository repo;

    public Page<Immeuble> list(String kw, Pageable p) {
        return (kw == null || kw.isBlank())
                ? repo.findAll(p)
                : repo.findByNomContainingIgnoreCaseOrAdresseContainingIgnoreCase(kw, kw, p);
    }

    public Immeuble save(Immeuble i) {
        return repo.save(i);
    }

    public Immeuble getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Immeuble non trouvé"));
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

}
