package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Gestion des Véhicules", description = "Endpoints de gestion de la flotte de véhicules")
@RestController
@AllArgsConstructor
@RequestMapping("/vehicule")
public class VehiculeRestController {

    private final IVehiculeService vehiculeService;

    // http://localhost:8089/gestionprojets/vehicule/retrieve-all-vehicules
    @Operation(summary = "Récupérer tous les véhicules", description = "Retourne la liste complète des véhicules du parc automobile")
    @GetMapping("/retrieve-all-vehicules")
    public List<Vehicule> getVehicules() {
        return vehiculeService.retrieveAllVehicules();
    }

    // http://localhost:8089/gestionprojets/vehicule/retrieve-vehicule/1
    @Operation(summary = "Récupérer un véhicule par son ID", description = "Retourne les détails techniques et statut d'un véhicule")
    @GetMapping("/retrieve-vehicule/{vehicule-id}")
    public Vehicule retrieveVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        return vehiculeService.retrieveVehicule(vehiculeId);
    }

    // http://localhost:8089/gestionprojets/vehicule/add-vehicule
    @Operation(summary = "Ajouter un véhicule", description = "Enregistre un nouveau véhicule dans le parc automobile")
    @PostMapping("/add-vehicule")
    public Vehicule addVehicule(@RequestBody Vehicule vehicule) {
        return vehiculeService.addVehicule(vehicule);
    }

    // http://localhost:8089/gestionprojets/vehicule/modify-vehicule
    @Operation(summary = "Modifier un véhicule", description = "Met à jour les informations d'un véhicule")
    @PutMapping("/modify-vehicule")
    public Vehicule modifyVehicule(@RequestBody Vehicule vehicule) {
        return vehiculeService.modifyVehicule(vehicule);
    }

    // http://localhost:8089/gestionprojets/vehicule/remove-vehicule/1
    @Operation(summary = "Supprimer un véhicule", description = "Supprime un véhicule du parc automobile par son identifiant")
    @DeleteMapping("/remove-vehicule/{vehicule-id}")
    public void removeVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        vehiculeService.removeVehicule(vehiculeId);
    }

    // http://localhost:8089/gestionprojets/vehicule/affecter-agence/1/2
    @Operation(summary = "Affecter un véhicule à une agence", description = "Associe le véhicule à une agence locale spécifique")
    @PutMapping("/affecter-agence/{vehicule-id}/{agence-id}")
    public void affecterVehiculeAAgence(@PathVariable("vehicule-id") Long vehiculeId,
                                       @PathVariable("agence-id") Long agenceId) {
        vehiculeService.affecterVehiculeAAgence(vehiculeId, agenceId);
    }

    // http://localhost:8089/gestionprojets/vehicule/affecter-vehicule/1/2
    @Operation(summary = "Rattacher un véhicule à une agence (Scénario 2)", description = "Associe le véhicule neuf à son agence de rattachement (ex: agence de Sfax)")
    @PutMapping("/affecter-vehicule/{vehicule-id}/{agence-id}")
    public Vehicule affecterVehicule(@PathVariable("vehicule-id") Long vehiculeId,
                                     @PathVariable("agence-id") Long agenceId) {
        return vehiculeService.affecterVehicule(vehiculeId, agenceId);
    }

    // http://localhost:8089/gestionprojets/vehicule/affecter-equipement/1/2
    @Operation(summary = "Installer un équipement sur un véhicule (Scénario 3)", description = "Associe un équipement (ex: siège bébé) à un véhicule loué (@ManyToMany)")
    @PutMapping("/affecter-equipement/{vehicule-id}/{equipement-id}")
    public Vehicule affecterEquipement(@PathVariable("vehicule-id") Long vehiculeId,
                                       @PathVariable("equipement-id") Long equipementId) {
        return vehiculeService.affecterEquipement(vehiculeId, equipementId);
    }

    // http://localhost:8089/gestionprojets/vehicule/desaffecter-equipement/1/2
    @Operation(summary = "Retirer un équipement d'un véhicule (Scénario 3)", description = "Retire un équipement (ex: siège bébé) du véhicule au retour (@ManyToMany)")
    @PutMapping("/desaffecter-equipement/{vehicule-id}/{equipement-id}")
    public Vehicule desaffecterEquipement(@PathVariable("vehicule-id") Long vehiculeId,
                                          @PathVariable("equipement-id") Long equipementId) {
        return vehiculeService.desaffecterEquipement(vehiculeId, equipementId);
    }

    // Scénario 1 : Rechercher tous les véhicules ayant une marque précise
    @Operation(summary = "Rechercher des véhicules par marque (Scénario 1)", description = "Retourne tous les véhicules correspondant exactement à la marque saisie")
    @GetMapping("/par-marque")
    public List<Vehicule> findByMarque(@RequestParam("marque") String marque) {
        return vehiculeService.findByMarque(marque);
    }

    // Scénario 2 : Rechercher tous les véhicules d'une catégorie donnée
    @Operation(summary = "Rechercher des véhicules par catégorie (Scénario 2)", description = "Retourne tous les véhicules appartenant à la catégorie spécifiée")
    @GetMapping("/par-categorie")
    public List<Vehicule> findByCategorie(@RequestParam("categorie") CategorieVehicule categorie) {
        return vehiculeService.findByCategorie(categorie);
    }

    // Scénario 3 : Rechercher les véhicules ayant un statut DISPONIBLE
    @Operation(summary = "Rechercher les véhicules disponibles (Scénario 3)", description = "Retourne tous les véhicules ayant le statut DISPONIBLE")
    @GetMapping("/disponibles")
    public List<Vehicule> findVehiculesDisponibles() {
        return vehiculeService.findVehiculesDisponibles();
    }

    // Scénario 5 : Rechercher les véhicules dont la marque contient une chaîne saisie
    @Operation(summary = "Rechercher par marque partielle (Scénario 5)", description = "Retourne les véhicules dont la marque contient la chaîne saisie")
    @GetMapping("/marque-contient")
    public List<Vehicule> findByMarqueContaining(@RequestParam("marque") String marque) {
        return vehiculeService.findByMarqueContaining(marque);
    }

    // Scénario 6 : Rechercher les véhicules dont le modèle commence par une chaîne saisie
    @Operation(summary = "Rechercher par préfixe de modèle (Scénario 6)", description = "Retourne les véhicules dont le modèle commence par la chaîne saisie")
    @GetMapping("/modele-commence-par")
    public List<Vehicule> findByModeleStartingWith(@RequestParam("prefixe") String prefixe) {
        return vehiculeService.findByModeleStartingWith(prefixe);
    }

    // Scénario 8 : Rechercher les véhicules dont le tarif est supérieur à 100 DT
    @Operation(summary = "Rechercher par tarif supérieur (Scénario 8)", description = "Retourne les véhicules dont le tarif journalier est strictement supérieur au montant (100 DT par défaut)")
    @GetMapping("/tarif-superieur")
    public List<Vehicule> findByTarifGreaterThan(@RequestParam(name = "tarif", defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.findByTarifGreaterThan(tarif);
    }

    // Scénario 9 : Rechercher les véhicules dont le tarif est inférieur à 50 DT
    @Operation(summary = "Rechercher par tarif inférieur (Scénario 9)", description = "Retourne les véhicules dont le tarif journalier est strictement inférieur au montant (50 DT par défaut)")
    @GetMapping("/tarif-inferieur")
    public List<Vehicule> findByTarifLessThan(@RequestParam(name = "tarif", defaultValue = "50") BigDecimal tarif) {
        return vehiculeService.findByTarifLessThan(tarif);
    }

    // Scénario 10 : Rechercher les véhicules dont le tarif est supérieur ou égal à 80 DT
    @Operation(summary = "Rechercher par tarif supérieur ou égal (Scénario 10)", description = "Retourne les véhicules dont le tarif journalier est supérieur ou égal au montant (80 DT par défaut)")
    @GetMapping("/tarif-superieur-egal")
    public List<Vehicule> findByTarifGreaterThanEqual(@RequestParam(name = "tarif", defaultValue = "80") BigDecimal tarif) {
        return vehiculeService.findByTarifGreaterThanEqual(tarif);
    }

    // Scénario 11 : Rechercher les véhicules d'une marque donnée ET ayant le statut DISPONIBLE
    @Operation(summary = "Rechercher par marque et statut DISPONIBLE (Scénario 11)", description = "Retourne les véhicules disponibles de la marque saisie")
    @GetMapping("/marque-disponibles")
    public List<Vehicule> findByMarqueAndStatutDisponible(@RequestParam("marque") String marque) {
        return vehiculeService.findByMarqueAndStatutDisponible(marque);
    }

    // Scénario 12 : Rechercher les véhicules appartenant à la catégorie SUV OU BERLINE
    @Operation(summary = "Rechercher par deux catégories (Scénario 12)", description = "Retourne les véhicules appartenant à la catégorie 1 OU à la catégorie 2 (SUV ou BERLINE par défaut)")
    @GetMapping("/categories-ou")
    public List<Vehicule> findByCategorieOrCategorie(
            @RequestParam(name = "cat1", defaultValue = "SUV") CategorieVehicule cat1,
            @RequestParam(name = "cat2", defaultValue = "BERLINE") CategorieVehicule cat2) {
        return vehiculeService.findByCategorieOrCategorie(cat1, cat2);
    }

    // Scénario 13 : Rechercher les véhicules d'une marque donnée ET dont le tarif est inférieur à 100 DT
    @Operation(summary = "Rechercher par marque et tarif inférieur (Scénario 13)", description = "Retourne les véhicules d'une marque donnée dont le tarif journalier est inférieur au montant (100 DT par défaut)")
    @GetMapping("/marque-tarif-inferieur")
    public List<Vehicule> findByMarqueAndTarifLessThan(
            @RequestParam("marque") String marque,
            @RequestParam(name = "tarif", defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.findByMarqueAndTarifLessThan(marque, tarif);
    }

    // Scénario 17 : Afficher les véhicules disponibles classés par tarif croissant
    @Operation(summary = "Véhicules disponibles triés par tarif croissant (Scénario 17)", description = "Retourne les véhicules disponibles ordonnés du moins cher au plus cher")
    @GetMapping("/disponibles-tries-croissant")
    public List<Vehicule> findVehiculesDisponiblesOrderByTarifAsc() {
        return vehiculeService.findVehiculesDisponiblesOrderByTarifAsc();
    }

    // Scénario 18 : Afficher les véhicules classés par tarif décroissant
    @Operation(summary = "Véhicules triés par tarif décroissant (Scénario 18)", description = "Retourne tous les véhicules ordonnés du plus cher au moins cher")
    @GetMapping("/tries-tarif-decroissant")
    public List<Vehicule> findAllOrderByTarifDesc() {
        return vehiculeService.findAllOrderByTarifDesc();
    }
}
