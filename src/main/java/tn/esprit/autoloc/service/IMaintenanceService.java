package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Maintenance;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceService {

    List<Maintenance> retrieveAllMaintenances();

    Maintenance retrieveMaintenance(Long idMaintenance);

    Maintenance addMaintenance(Maintenance maintenance);

    void removeMaintenance(Long idMaintenance);

    Maintenance modifyMaintenance(Maintenance maintenance);

    void affecterMaintenanceAVehicule(Long idMaintenance, Long idVehicule);

    // Scénario 16
    List<Maintenance> findByDateFinBetween(LocalDate dateDebut, LocalDate dateFin);
}
