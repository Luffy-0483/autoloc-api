package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdClient(Long idClient);

    List<Reservation> findByVehiculeIdVehicule(Long idVehicule);

    List<Reservation> findByStatut(StatutReservation statut);

    // Scénario 14 : Rechercher les réservations dont la date de début est postérieure à une date donnée
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // Scénario 15 : Rechercher les réservations dont la date de fin est antérieure à une date donnée
    List<Reservation> findByDateFinBefore(LocalDate date);

    // ==================== ATELIER & COURS SPRING DATA JPA - JPQL ====================

    // Atelier JPQL 2 : Afficher les réservations effectuées par un client
    @Query("SELECT r FROM Reservation r WHERE r.client.idClient = :idClient")
    List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);

    // Atelier JPQL 4 : Compter le nombre de réservations effectuées par chaque client (GROUP BY)
    @Query("SELECT c.nom, COUNT(r) FROM Client c LEFT JOIN c.reservations r GROUP BY c.idClient, c.nom")
    List<Object[]> countReservationsByClient();

    // Cours JPQL : Fonctions temporelles (CURRENT_DATE)
    @Query("SELECT r FROM Reservation r WHERE r.dateDebut > CURRENT_DATE ORDER BY r.dateDebut ASC")
    List<Reservation> findUpcomingReservations();

    // Cours JPQL : Fonctions temporelles avec FUNCTION('MONTH', ...) et FUNCTION('YEAR', ...)
    @Query("SELECT r FROM Reservation r WHERE FUNCTION('MONTH', r.dateDebut) = FUNCTION('MONTH', CURRENT_DATE) " +
           "AND FUNCTION('YEAR', r.dateDebut) = FUNCTION('YEAR', CURRENT_DATE)")
    List<Reservation> findReservationsOfCurrentMonth();
}
