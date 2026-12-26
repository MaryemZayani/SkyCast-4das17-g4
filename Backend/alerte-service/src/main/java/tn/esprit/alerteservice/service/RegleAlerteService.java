package tn.esprit.alerteservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.alerteservice.exception.ResourceNotFoundException;
import tn.esprit.alerteservice.model.RegleAlerte;
import tn.esprit.alerteservice.repository.RegleAlerteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegleAlerteService {

    private final RegleAlerteRepository repository;

    public List<RegleAlerte> findAll() {
        return repository.findAll();
    }

    public RegleAlerte findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Regle introuvable : " + id));
    }

    public RegleAlerte create(RegleAlerte regle) {
        regle.setId(null);
        return repository.save(regle);
    }

    public RegleAlerte update(String id, RegleAlerte data) {
        RegleAlerte existante = findById(id);
        existante.setType(data.getType());
        existante.setParametre(data.getParametre());
        existante.setOperateur(data.getOperateur());
        existante.setSeuil(data.getSeuil());
        existante.setNiveauAlerte(data.getNiveauAlerte());
        existante.setActif(data.getActif());
        return repository.save(existante);
    }

    public void delete(String id) {
        findById(id);
        repository.deleteById(id);
    }
}
