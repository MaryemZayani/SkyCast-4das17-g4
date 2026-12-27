package tn.esprit.alerteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.alerteservice.model.Notification;
import tn.esprit.alerteservice.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    // GET /api/notifications?utilisateurId=1 -> 200 (USER)
    // TODO : plus tard, lire l'utilisateurId dans le token JWT au lieu du parametre
    @GetMapping
    public List<Notification> getByUtilisateur(@RequestParam Long utilisateurId) {
        return service.findByUtilisateur(utilisateurId);
    }

    // 200 / 404
    @GetMapping("/{id}")
    public Notification getById(@PathVariable String id) {
        return service.findById(id);
    }

    // Marquer comme lue : 200 / 404
    @PutMapping("/{id}/lue")
    public Notification marquerLue(@PathVariable String id) {
        return service.marquerLue(id);
    }

    // 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
