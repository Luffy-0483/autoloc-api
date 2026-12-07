package tn.esprit.autoloc.service.affectation;

import tn.esprit.autoloc.domain.*;

/**
 * Service centralisé de gestion des affectations et désaffectations JPA.
 * Couvre les trois types de relations enseignés :
 * - OneToOne (Contrat <-> Reservation)
 * - OneToMany / ManyToOne (Agence <-> Employe, Agence <-> Vehicule, Vehicule <-> Maintenance, Contrat <-> Paiement, Reservation <-> Client/Vehicule)
 * - ManyToMany (Vehicule <-> Equipement)
 */
public interface IAffectationService {

    // ==================== 1. ONE-TO-ONE ====================

    Contrat affecterContratAReservation(Long idContrat, Long idReservation);

    Contrat ajouterContratEtAffecterAReservation(Contrat contrat, Long idReservation);

    Contrat desaffecterContratDeReservation(Long idContrat);

    // ==================== 2. ONE-TO-MANY / MANY-TO-ONE ====================

    Employe affecterEmployeAAgence(Long idEmploye, Long idAgence);

    Employe desaffecterEmployeDeAgence(Long idEmploye);

    Agence ajouterAgenceAvecEmployes(Agence agence);

    Vehicule affecterVehiculeAAgence(Long idVehicule, Long idAgence);

    Vehicule desaffecterVehiculeDeAgence(Long idVehicule);

    Maintenance affecterMaintenanceAVehicule(Long idMaintenance, Long idVehicule);

    Maintenance desaffecterMaintenanceDeVehicule(Long idMaintenance);

    Paiement affecterPaiementAContrat(Long idPaiement, Long idContrat);

    Paiement desaffecterPaiementDeContrat(Long idPaiement);

    Reservation affecterReservationAClientEtVehicule(Long idReservation, Long idClient, Long idVehicule);

    Reservation desaffecterReservation(Long idReservation);

    // ==================== 3. MANY-TO-MANY ====================

    Vehicule affecterEquipementAVehicule(Long idVehicule, Long idEquipement);

    Vehicule desaffecterEquipementDeVehicule(Long idVehicule, Long idEquipement);
}
