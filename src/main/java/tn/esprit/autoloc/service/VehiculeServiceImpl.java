package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.journalisation.JournalisationService;
import tn.esprit.autoloc.service.validation.VehiculeValidator;
import tn.esprit.autoloc.web.dto.CategorieTarifMoyenDTO;
import tn.esprit.autoloc.web.dto.VehiculeStatsDTO;
import tn.esprit.autoloc.web.dto.VehiculeTarifDTO;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de gestion des véhicules.
 * Refactorisé selon l'Atelier GoF & SOLID :
 * - SOLID SRP : délégation de la validation à VehiculeValidator et de la journalisation à JournalisationService.
 * - SOLID DIP : dépendance vers l'interface d'abstraction VehiculeRepository injectée par Spring.
 * - SOLID ISP : implémente les interfaces ségréguées de consultation, gestion et affectation.
 */
@Service
@AllArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final EquipementRepository equipementRepository;
    private final VehiculeValidator vehiculeValidator;
    private final JournalisationService journalisationService;

    @Override
    public List<Vehicule> retrieveAllVehicules() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule retrieveVehicule(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable avec l'id : " + idVehicule));
    }

    @Override
    public Vehicule addVehicule(Vehicule vehicule) {
        return ajouter(vehicule);
    }

    /**
     * Méthode refactorisée selon l'Atelier Partie B.1 (SRP & DIP).
     * Ne cumule plus la validation métier ni la journalisation directement.
     */
    @Override
    public Vehicule ajouter(Vehicule vehicule) {
        // 1. Délégation de la validation métier (SRP)
        vehiculeValidator.validerTarif(vehicule);

        // 2. Délégation de la journalisation (SRP)
        journalisationService.journaliser("Ajout du véhicule immatriculé : " + vehicule.getImmatriculation());

        // 3. Persistance via l'abstraction repository (DIP)
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public double calculerTarif(Vehicule vehicule, int nombreJours) {
        vehiculeValidator.validerNombreJours(nombreJours);
        if (vehicule == null || vehicule.getTarifJournalier() == null) {
            throw new IllegalArgumentException("Véhicule invalide pour le calcul du tarif");
        }
        return vehicule.getTarifJournalier().doubleValue() * nombreJours;
    }

    @Override
    public void removeVehicule(Long idVehicule) {
        if (!vehiculeRepository.existsById(idVehicule)) {
            throw new ResourceNotFoundException("Impossible de supprimer : Vehicule introuvable avec l'id : " + idVehicule);
        }
        journalisationService.journaliser("Suppression du véhicule id : " + idVehicule);
        vehiculeRepository.deleteById(idVehicule);
    }

    @Override
    public Vehicule modifyVehicule(Vehicule vehicule) {
        vehiculeValidator.validerTarif(vehicule);
        journalisationService.journaliser("Modification du véhicule id : " + vehicule.getIdVehicule());
        return vehiculeRepository.save(vehicule);
    }

    /**
     * Scénario 2 : Rattachement d'un véhicule neuf à une agence (ex: agence de Sfax).
     */
    @Override
    @Transactional
    public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable avec l'id : " + idAgence));
        vehicule.setAgence(agence);
        journalisationService.journaliser("Affectation du véhicule " + idVehicule + " à l'agence " + idAgence);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public void affecterVehiculeAAgence(Long idVehicule, Long idAgence) {
        affecterVehicule(idVehicule, idAgence);
    }

    /**
     * Scénario 3 : Installation d'un équipement (ex: siège bébé) sur un véhicule (@ManyToMany).
     */
    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable avec l'id : " + idEquipement));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        boolean dejaAssigne = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement() != null && e.getIdEquipement().equals(idEquipement));
        if (!dejaAssigne) {
            vehicule.getEquipements().add(equipement);
        }
        journalisationService.journaliser("Installation de l'équipement " + idEquipement + " sur le véhicule " + idVehicule);
        return vehiculeRepository.save(vehicule);
    }

    /**
     * Scénario 3 : Retrait d'un équipement (ex: siège bébé) du véhicule au retour (@ManyToMany).
     */
    @Override
    @Transactional
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = retrieveVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable avec l'id : " + idEquipement));

        if (vehicule.getEquipements() != null) {
            vehicule.getEquipements().removeIf(e -> e.getIdEquipement() != null && e.getIdEquipement().equals(idEquipement));
        }
        journalisationService.journaliser("Retrait de l'équipement " + idEquipement + " du véhicule " + idVehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> findByMarque(String marque) {
        return vehiculeRepository.findByMarque(marque);
    }

    @Override
    public List<Vehicule> findByCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie);
    }

    @Override
    public List<Vehicule> findVehiculesDisponibles() {
        return vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> findByMarqueContaining(String marque) {
        return vehiculeRepository.findByMarqueContainingIgnoreCase(marque);
    }

    @Override
    public List<Vehicule> findByModeleStartingWith(String prefixe) {
        return vehiculeRepository.findByModeleStartingWithIgnoreCase(prefixe);
    }

    @Override
    public List<Vehicule> findByTarifGreaterThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif);
    }

    @Override
    public List<Vehicule> findByTarifLessThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif);
    }

    @Override
    public List<Vehicule> findByTarifGreaterThanEqual(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqual(tarif);
    }

    @Override
    public List<Vehicule> findByMarqueAndStatutDisponible(String marque) {
        return vehiculeRepository.findByMarqueAndStatut(marque, StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> findByCategorieOrCategorie(CategorieVehicule cat1, CategorieVehicule cat2) {
        return vehiculeRepository.findByCategorieOrCategorie(cat1, cat2);
    }

    @Override
    public List<Vehicule> findByMarqueAndTarifLessThan(String marque, BigDecimal tarif) {
        return vehiculeRepository.findByMarqueAndTarifJournalierLessThan(marque, tarif);
    }

    @Override
    public List<Vehicule> findVehiculesDisponiblesOrderByTarifAsc() {
        return vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> findAllOrderByTarifDesc() {
        return vehiculeRepository.findAllByOrderByTarifJournalierDesc();
    }

    // ==================== ATELIER & COURS JPQL ====================

    @Override
    public List<Vehicule> getVehiculesByAgence(Long idAgence) {
        return vehiculeRepository.getVehiculesByAgence(idAgence);
    }

    @Override
    public List<Object[]> countVehiculesByAgence() {
        return vehiculeRepository.countVehiculesByAgence();
    }

    @Override
    public List<VehiculeTarifDTO> findVehiculesTarifWithAgence() {
        return vehiculeRepository.findVehiculesTarifWithAgence();
    }

    @Override
    public List<Vehicule> findVehiculesAboveAverageTarif() {
        return vehiculeRepository.findVehiculesAboveAverageTarif();
    }

    @Override
    public List<Vehicule> findVehiculesByEquipementId(Long idEquipement) {
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable avec l'id : " + idEquipement));
        return vehiculeRepository.findVehiculesByEquipement(equipement);
    }

    @Override
    public VehiculeStatsDTO getVehiculeStats() {
        return vehiculeRepository.getVehiculeStats();
    }

    @Override
    public List<CategorieTarifMoyenDTO> findCategoriesWithHighAverageTarif(Double seuil) {
        return vehiculeRepository.findCategoriesWithHighAverageTarif(seuil);
    }

    @Override
    @Transactional
    public int updateStatutVehicule(StatutVehicule statut, Long idVehicule) {
        if (!vehiculeRepository.existsById(idVehicule)) {
            throw new ResourceNotFoundException("Vehicule introuvable avec l'id : " + idVehicule);
        }
        journalisationService.journaliser("Mise à jour JPQL du statut du véhicule " + idVehicule + " -> " + statut);
        return vehiculeRepository.updateStatutVehicule(statut, idVehicule);
    }
}
