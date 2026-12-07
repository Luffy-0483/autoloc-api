package tn.esprit.autoloc.web.controller.affectation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.affectation.IAffectationService;

/**
 * Contrôleur dédié aux opérations d'affectation et de désaffectation @OneToOne.
 * Exemple du domaine : Contrat (côté propriétaire) <-> Reservation (côté inverse).
 */
@Tag(name = "Affectations OneToOne", description = "Gestion des affectations et désaffectations sur les relations @OneToOne (Contrat <-> Réservation)")
@RestController
@AllArgsConstructor
@RequestMapping("/affectation/one-to-one")
public class OneToOneAffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Affecter un contrat existant à une réservation",
            description = "Met à jour le côté propriétaire (Contrat) pour lier la réservation sans recréer les entités")
    @PutMapping("/contrat-reservation/{idContrat}/{idReservation}")
    public Contrat affecterContratAReservation(@PathVariable("idContrat") Long idContrat,
                                               @PathVariable("idReservation") Long idReservation) {
        return affectationService.affecterContratAReservation(idContrat, idReservation);
    }

    @Operation(summary = "Créer un contrat et l'affecter à une réservation existante",
            description = "Enregistre un nouveau Contrat et l'affecte directement à la Réservation existante")
    @PostMapping("/ajouter-contrat-affecter/{idReservation}")
    public Contrat ajouterContratEtAffecterAReservation(@RequestBody Contrat contrat,
                                                         @PathVariable("idReservation") Long idReservation) {
        return affectationService.ajouterContratEtAffecterAReservation(contrat, idReservation);
    }

    @Operation(summary = "Désaffecter un contrat d'une réservation (@OneToOne)",
            description = "Supprime le lien entre le Contrat et sa Réservation (setReservation(null)) sans supprimer les entités")
    @PutMapping("/desaffecter-contrat/{idContrat}")
    public Contrat desaffecterContratDeReservation(@PathVariable("idContrat") Long idContrat) {
        return affectationService.desaffecterContratDeReservation(idContrat);
    }
}
