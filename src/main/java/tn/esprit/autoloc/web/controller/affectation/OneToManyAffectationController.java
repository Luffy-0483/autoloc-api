package tn.esprit.autoloc.web.controller.affectation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.service.affectation.IAffectationService;

/**
 * Contrôleur dédié aux opérations d'affectation et de désaffectation @OneToMany / @ManyToOne.
 * Toutes les opérations s'effectuent sur le côté propriétaire (entité portant la @JoinColumn).
 */
@Tag(name = "Affectations OneToMany / ManyToOne", description = "Gestion des affectations et désaffectations sur les relations @OneToMany / @ManyToOne")
@RestController
@AllArgsConstructor
@RequestMapping("/affectation/one-to-many")
public class OneToManyAffectationController {

    private final IAffectationService affectationService;

    // ==================== Agence <-> Employe ====================

    @Operation(summary = "Créer une agence et lui affecter une liste d'employés",
            description = "1er cas OneToMany bidirectionnel : sauvegarde l'agence puis affecte chaque employé côté propriétaire")
    @PostMapping("/agence-avec-employes")
    public Agence ajouterAgenceAvecEmployes(@RequestBody Agence agence) {
        return affectationService.ajouterAgenceAvecEmployes(agence);
    }

    @Operation(summary = "Affecter un employé existant à une agence",
            description = "2ème cas OneToMany bidirectionnel : met à jour le côté propriétaire Employe")
    @PutMapping("/employe-agence/{idEmploye}/{idAgence}")
    public Employe affecterEmployeAAgence(@PathVariable("idEmploye") Long idEmploye,
                                          @PathVariable("idAgence") Long idAgence) {
        return affectationService.affecterEmployeAAgence(idEmploye, idAgence);
    }

    @Operation(summary = "Désaffecter un employé de son agence",
            description = "Met à null la référence d'agence sur Employe sans supprimer l'employé ni l'agence")
    @PutMapping("/desaffecter-employe/{idEmploye}")
    public Employe desaffecterEmployeDeAgence(@PathVariable("idEmploye") Long idEmploye) {
        return affectationService.desaffecterEmployeDeAgence(idEmploye);
    }

    // ==================== Agence <-> Vehicule ====================

    @Operation(summary = "Affecter un véhicule à une agence",
            description = "Associe le véhicule à son agence de rattachement (côté propriétaire Vehicule)")
    @PutMapping("/vehicule-agence/{idVehicule}/{idAgence}")
    public Vehicule affecterVehiculeAAgence(@PathVariable("idVehicule") Long idVehicule,
                                            @PathVariable("idAgence") Long idAgence) {
        return affectationService.affecterVehiculeAAgence(idVehicule, idAgence);
    }

    @Operation(summary = "Désaffecter un véhicule de son agence",
            description = "Détache un véhicule de son agence (setAgence(null))")
    @PutMapping("/desaffecter-vehicule/{idVehicule}")
    public Vehicule desaffecterVehiculeDeAgence(@PathVariable("idVehicule") Long idVehicule) {
        return affectationService.desaffecterVehiculeDeAgence(idVehicule);
    }

    // ==================== Vehicule <-> Maintenance ====================

    @Operation(summary = "Affecter une maintenance à un véhicule",
            description = "Associe une opération de maintenance au véhicule concerné")
    @PutMapping("/maintenance-vehicule/{idMaintenance}/{idVehicule}")
    public Maintenance affecterMaintenanceAVehicule(@PathVariable("idMaintenance") Long idMaintenance,
                                                    @PathVariable("idVehicule") Long idVehicule) {
        return affectationService.affecterMaintenanceAVehicule(idMaintenance, idVehicule);
    }

    @Operation(summary = "Désaffecter une maintenance d'un véhicule",
            description = "Supprime le lien entre la maintenance et le véhicule")
    @PutMapping("/desaffecter-maintenance/{idMaintenance}")
    public Maintenance desaffecterMaintenanceDeVehicule(@PathVariable("idMaintenance") Long idMaintenance) {
        return affectationService.desaffecterMaintenanceDeVehicule(idMaintenance);
    }

    // ==================== Contrat <-> Paiement ====================

    @Operation(summary = "Affecter un paiement à un contrat",
            description = "Associe un règlement existant à un contrat de location")
    @PutMapping("/paiement-contrat/{idPaiement}/{idContrat}")
    public Paiement affecterPaiementAContrat(@PathVariable("idPaiement") Long idPaiement,
                                             @PathVariable("idContrat") Long idContrat) {
        return affectationService.affecterPaiementAContrat(idPaiement, idContrat);
    }

    @Operation(summary = "Désaffecter un paiement de son contrat",
            description = "Détache le paiement du contrat sans supprimer les enregistrements")
    @PutMapping("/desaffecter-paiement/{idPaiement}")
    public Paiement desaffecterPaiementDeContrat(@PathVariable("idPaiement") Long idPaiement) {
        return affectationService.desaffecterPaiementDeContrat(idPaiement);
    }

    // ==================== Reservation <-> Client & Vehicule ====================

    @Operation(summary = "Affecter une réservation à un client et un véhicule",
            description = "Met à jour les références client et véhicule sur la réservation")
    @PutMapping("/reservation-client-vehicule/{idReservation}/{idClient}/{idVehicule}")
    public Reservation affecterReservationAClientEtVehicule(@PathVariable("idReservation") Long idReservation,
                                                              @PathVariable("idClient") Long idClient,
                                                              @PathVariable("idVehicule") Long idVehicule) {
        return affectationService.affecterReservationAClientEtVehicule(idReservation, idClient, idVehicule);
    }

    @Operation(summary = "Désaffecter une réservation (client et véhicule)",
            description = "Supprime les liens vers le client et le véhicule sans supprimer la réservation")
    @PutMapping("/desaffecter-reservation/{idReservation}")
    public Reservation desaffecterReservation(@PathVariable("idReservation") Long idReservation) {
        return affectationService.desaffecterReservation(idReservation);
    }
}
