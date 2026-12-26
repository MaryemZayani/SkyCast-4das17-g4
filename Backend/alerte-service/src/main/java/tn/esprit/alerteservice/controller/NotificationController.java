package tn.esprit.alerteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
}
