package tn.esprit.autoloc.service.isp;

import tn.esprit.autoloc.domain.Vehicule;

/**
 * SOLID ISP (Interface Segregation Principle).
 * Interface ségréguée dédiée à l'affectation organisationnelle d'un véhicule à une agence et de ses équipements.
 */
public interface IVehiculeAffectationService {

    void affecterVehiculeAAgence(Long idVehicule, Long idAgence);

    /**
     * Scénario 2 : Rattacher un véhicule (ex: véhicule neuf) à une agence (ex: agence de Sfax).
     */
    Vehicule affecterVehicule(Long idVehicule, Long idAgence);

    /**
     * Scénario 3 : Installer un équipement (ex: siège bébé) sur un véhicule (@ManyToMany).
     */
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    /**
     * Scénario 3 : Retirer un équipement d'un véhicule lors du retour (@ManyToMany).
     */
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);
}
