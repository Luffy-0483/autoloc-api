package tn.esprit.autoloc.service.isp;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

/**
 * SOLID ISP (Interface Segregation Principle).
 * Interface ségréguée réservée aux opérations de lecture / consultation du catalogue de véhicules.
 */
public interface IVehiculeConsultationService {

    List<Vehicule> retrieveAllVehicules();

    Vehicule retrieveVehicule(Long idVehicule);

    /**
     * Méthode conforme à l'atelier AutoLoc (Partie A & B).
     */
    double calculerTarif(Vehicule vehicule, int nombreJours);

    // Scénario 1
    List<Vehicule> findByMarque(String marque);

    // Scénario 2
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // Scénario 3
    List<Vehicule> findVehiculesDisponibles();

    // Scénario 5
    List<Vehicule> findByMarqueContaining(String marque);

    // Scénario 6
    List<Vehicule> findByModeleStartingWith(String prefixe);

    // Scénario 8
    List<Vehicule> findByTarifGreaterThan(BigDecimal tarif);

    // Scénario 9
    List<Vehicule> findByTarifLessThan(BigDecimal tarif);

    // Scénario 10
    List<Vehicule> findByTarifGreaterThanEqual(BigDecimal tarif);

    // Scénario 11
    List<Vehicule> findByMarqueAndStatutDisponible(String marque);

    // Scénario 12
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule cat1, CategorieVehicule cat2);

    // Scénario 13
    List<Vehicule> findByMarqueAndTarifLessThan(String marque, BigDecimal tarif);

    // Scénario 17
    List<Vehicule> findVehiculesDisponiblesOrderByTarifAsc();

    // Scénario 18
    List<Vehicule> findAllOrderByTarifDesc();
}
