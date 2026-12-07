package tn.esprit.autoloc.service.affectation;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.util.ArrayList;

/**
 * Implémentation transactionnelle des opérations d'affectation et de désaffectation JPA.
 * Chaque opération manipule systématiquement le côté propriétaire (parent) de la relation
 * et est annotée @Transactional pour garantir l'atomicité en base de données.
 */
@Service
@AllArgsConstructor
public class AffectationServiceImpl implements IAffectationService {

    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;
    private final EmployeRepository employeRepository;
    private final AgenceRepository agenceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PaiementRepository paiementRepository;
    private final ClientRepository clientRepository;
    private final EquipementRepository equipementRepository;

    // ==================== 1. ONE-TO-ONE (Contrat propriétaire -> Reservation) ====================

    @Override
    @Transactional
    public Contrat affecterContratAReservation(Long idContrat, Long idReservation) {
        Contrat contrat = contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable avec l'id : " + idContrat));
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + idReservation));

        // Contrat est le côté propriétaire (@JoinColumn(name = "id_reservation"))
        contrat.setReservation(reservation);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public Contrat ajouterContratEtAffecterAReservation(Contrat contrat, Long idReservation) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + idReservation));

        contrat.setReservation(reservation);
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional
    public Contrat desaffecterContratDeReservation(Long idContrat) {
        Contrat contrat = contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable avec l'id : " + idContrat));

        // Désaffectation OneToOne : mise à null de la référence sans supprimer les entités
        contrat.setReservation(null);
        return contratRepository.save(contrat);
    }

    // ==================== 2. ONE-TO-MANY / MANY-TO-ONE ====================

    @Override
    @Transactional
    public Employe affecterEmployeAAgence(Long idEmploye, Long idAgence) {
        Employe employe = employeRepository.findById(idEmploye)
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable avec l'id : " + idEmploye));
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable avec l'id : " + idAgence));

        // Employe est le côté propriétaire (@ManyToOne @JoinColumn(name = "id_agence"))
        employe.setAgence(agence);
        return employeRepository.save(employe);
    }

    @Override
    @Transactional
    public Employe desaffecterEmployeDeAgence(Long idEmploye) {
        Employe employe = employeRepository.findById(idEmploye)
                .orElseThrow(() -> new ResourceNotFoundException("Employé introuvable avec l'id : " + idEmploye));

        employe.setAgence(null);
        return employeRepository.save(employe);
    }

    @Override
    @Transactional
    public Agence ajouterAgenceAvecEmployes(Agence agence) {
        Agence savedAgence = agenceRepository.save(agence);
        if (agence.getEmployes() != null) {
            agence.getEmployes().forEach(employe -> {
                // Affectation obligatoire sur le côté propriétaire (Employe)
                employe.setAgence(savedAgence);
                employeRepository.save(employe);
            });
        }
        return savedAgence;
    }

    @Override
    @Transactional
    public Vehicule affecterVehiculeAAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable avec l'id : " + idAgence));

        // Vehicule est le côté propriétaire (@ManyToOne @JoinColumn(name = "id_agence"))
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterVehiculeDeAgence(Long idVehicule) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));

        vehicule.setAgence(null);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Maintenance affecterMaintenanceAVehicule(Long idMaintenance, Long idVehicule) {
        Maintenance maintenance = maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable avec l'id : " + idMaintenance));
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));

        // Maintenance est le côté propriétaire (@ManyToOne @JoinColumn(name = "id_vehicule"))
        maintenance.setVehicule(vehicule);
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public Maintenance desaffecterMaintenanceDeVehicule(Long idMaintenance) {
        Maintenance maintenance = maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance introuvable avec l'id : " + idMaintenance));

        maintenance.setVehicule(null);
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional
    public Paiement affecterPaiementAContrat(Long idPaiement, Long idContrat) {
        Paiement paiement = paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable avec l'id : " + idPaiement));
        Contrat contrat = contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable avec l'id : " + idContrat));

        // Paiement est le côté propriétaire (@ManyToOne @JoinColumn(name = "id_contrat"))
        paiement.setContrat(contrat);
        return paiementRepository.save(paiement);
    }

    @Override
    @Transactional
    public Paiement desaffecterPaiementDeContrat(Long idPaiement) {
        Paiement paiement = paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable avec l'id : " + idPaiement));

        paiement.setContrat(null);
        return paiementRepository.save(paiement);
    }

    @Override
    @Transactional
    public Reservation affecterReservationAClientEtVehicule(Long idReservation, Long idClient, Long idVehicule) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + idReservation));
        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id : " + idClient));
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));

        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation desaffecterReservation(Long idReservation) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + idReservation));

        reservation.setClient(null);
        reservation.setVehicule(null);
        return reservationRepository.save(reservation);
    }

    // ==================== 3. MANY-TO-MANY (Vehicule propriétaire <-> Equipement) ====================

    @Override
    @Transactional
    public Vehicule affecterEquipementAVehicule(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement introuvable avec l'id : " + idEquipement));

        // Vehicule est le côté propriétaire (@JoinTable(name = "vehicule_equipement"))
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        boolean dejaPresent = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement() != null && e.getIdEquipement().equals(idEquipement));
        if (!dejaPresent) {
            vehicule.getEquipements().add(equipement);
        }
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterEquipementDeVehicule(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + idVehicule));
        if (!equipementRepository.existsById(idEquipement)) {
            throw new ResourceNotFoundException("Équipement introuvable avec l'id : " + idEquipement);
        }

        // On enlève l'équipement de la collection du parent propriétaire (Vehicule)
        if (vehicule.getEquipements() != null) {
            vehicule.getEquipements().removeIf(e -> e.getIdEquipement() != null && e.getIdEquipement().equals(idEquipement));
        }
        return vehiculeRepository.save(vehicule);
    }
}
