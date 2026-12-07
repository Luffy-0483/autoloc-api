package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {

    List<Reservation> retrieveAllReservations();

    Reservation retrieveReservation(Long idReservation);

    Reservation addReservation(Reservation reservation);

    void removeReservation(Long idReservation);

    Reservation modifyReservation(Reservation reservation);

    Reservation creerReservationEtAffecter(Reservation reservation, Long idClient, Long idVehicule);

    // Scénario 14
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // Scénario 15
    List<Reservation> findByDateFinBefore(LocalDate date);

    // ==================== ATELIER & COURS JPQL ====================

    // Atelier JPQL 2
    List<Reservation> getReservationsByClient(Long idClient);

    // Atelier JPQL 4
    List<Object[]> countReservationsByClient();

    // Cours JPQL : Fonctions temporelles
    List<Reservation> findUpcomingReservations();

    List<Reservation> findReservationsOfCurrentMonth();
}
