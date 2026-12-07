package tn.esprit.autoloc.web.controller.affectation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.affectation.IAffectationService;

/**
 * Contrôleur dédié aux opérations d'affectation et de désaffectation @ManyToMany.
 * Exemple du domaine : Vehicule (côté propriétaire avec @JoinTable) <-> Equipement (mappedBy).
 */
@Tag(name = "Affectations ManyToMany", description = "Gestion des affectations et désaffectations sur les relations @ManyToMany (Véhicule <-> Équipement)")
@RestController
@AllArgsConstructor
@RequestMapping("/affectation/many-to-many")
public class ManyToManyAffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Affecter un équipement à un véhicule (@ManyToMany)",
            description = "Ajoute l'équipement dans la collection du côté propriétaire (Vehicule) et persiste dans vehicule_equipement")
    @PutMapping("/vehicule-equipement/{idVehicule}/{idEquipement}")
    public Vehicule affecterEquipementAVehicule(@PathVariable("idVehicule") Long idVehicule,
                                                @PathVariable("idEquipement") Long idEquipement) {
        return affectationService.affecterEquipementAVehicule(idVehicule, idEquipement);
    }

    @Operation(summary = "Désaffecter un équipement d'un véhicule (@ManyToMany)",
            description = "Retire l'équipement de la collection du côté propriétaire (Vehicule) sans supprimer le véhicule ni l'équipement")
    @PutMapping("/desaffecter-equipement/{idVehicule}/{idEquipement}")
    public Vehicule desaffecterEquipementDeVehicule(@PathVariable("idVehicule") Long idVehicule,
                                                   @PathVariable("idEquipement") Long idEquipement) {
        return affectationService.desaffecterEquipementDeVehicule(idVehicule, idEquipement);
    }
}
