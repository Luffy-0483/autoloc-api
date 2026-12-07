package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.IReservationService;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Gestion des Réservations", description = "Endpoints de gestion des réservations de véhicules par les clients")
@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationRestController {

    private final IReservationService reservationService;

    // http://localhost:8089/gestionprojets/reservation/retrieve-all-reservations
    @Operation(summary = "Récupérer toutes les réservations", description = "Retourne l'ensemble des réservations enregistrées")
    @GetMapping("/retrieve-all-reservations")
    public List<Reservation> getReservations() {
        return reservationService.retrieveAllReservations();
    }

    // http://localhost:8089/gestionprojets/reservation/retrieve-reservation/1
    @Operation(summary = "Récupérer une réservation par ID", description = "Retourne les informations d'une réservation spécifique")
    @GetMapping("/retrieve-reservation/{reservation-id}")
    public Reservation retrieveReservation(@PathVariable("reservation-id") Long reservationId) {
        return reservationService.retrieveReservation(reservationId);
    }

    // http://localhost:8089/gestionprojets/reservation/add-reservation
    @Operation(summary = "Ajouter une réservation", description = "Crée une nouvelle réservation simple")
    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation reservation) {
        return reservationService.addReservation(reservation);
    }

    // http://localhost:8089/gestionprojets/reservation/modify-reservation
    @Operation(summary = "Modifier une réservation", description = "Met à jour une réservation existante")
    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }

    // http://localhost:8089/gestionprojets/reservation/remove-reservation/1
    @Operation(summary = "Supprimer une réservation", description = "Supprime une réservation selon son identifiant")
    @DeleteMapping("/remove-reservation/{reservation-id}")
    public void removeReservation(@PathVariable("reservation-id") Long reservationId) {
        reservationService.removeReservation(reservationId);
    }

    // http://localhost:8089/gestionprojets/reservation/creer-reservation-affecter/1/2
    @Operation(summary = "Créer une réservation et l'affecter", description = "Crée la réservation et l'affecte simultanément au client et au véhicule")
    @PostMapping("/creer-reservation-affecter/{client-id}/{vehicule-id}")
    public Reservation creerReservationEtAffecter(@RequestBody Reservation reservation,
                                                  @PathVariable("client-id") Long clientId,
                                                  @PathVariable("vehicule-id") Long vehiculeId) {
        return reservationService.creerReservationEtAffecter(reservation, clientId, vehiculeId);
    }

    // Scénario 14 : Rechercher les réservations dont la date de début est postérieure à une date donnée
    @Operation(summary = "Réservations débutant après une date (Scénario 14)", description = "Retourne les réservations dont la date de début est postérieure à la date fournie (format YYYY-MM-DD)")
    @GetMapping("/date-debut-apres")
    public List<Reservation> findByDateDebutAfter(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.findByDateDebutAfter(date);
    }

    // Scénario 15 : Rechercher les réservations dont la date de fin est antérieure à une date donnée
    @Operation(summary = "Réservations finissant avant une date (Scénario 15)", description = "Retourne les réservations dont la date de fin est antérieure à la date fournie (format YYYY-MM-DD)")
    @GetMapping("/date-fin-avant")
    public List<Reservation> findByDateFinBefore(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.findByDateFinBefore(date);
    }

    // ==================== ATELIER & COURS JPQL ====================

    // Atelier JPQL 2 : Afficher les réservations effectuées par un client
    @Operation(summary = "Réservations d'un client via JPQL (Atelier 2)", description = "Retourne toutes les réservations effectuées par un client donné")
    @GetMapping("/jpql/par-client/{client-id}")
    public List<Reservation> getReservationsByClient(@PathVariable("client-id") Long idClient) {
        return reservationService.getReservationsByClient(idClient);
    }

    // Atelier JPQL 4 : Compter le nombre de réservations effectuées par chaque client
    @Operation(summary = "Nombre de réservations par client via JPQL GROUP BY (Atelier 4)", description = "Retourne pour chaque client son nom et le nombre total de ses réservations")
    @GetMapping("/jpql/count-par-client")
    public List<Object[]> countReservationsByClient() {
        return reservationService.countReservationsByClient();
    }

    // Cours JPQL : Fonctions temporelles (CURRENT_DATE)
    @Operation(summary = "Réservations à venir via CURRENT_DATE (JPQL)", description = "Retourne les réservations dont la date de début est postérieure à la date courante")
    @GetMapping("/jpql/a-venir")
    public List<Reservation> findUpcomingReservations() {
        return reservationService.findUpcomingReservations();
    }

    // Cours JPQL : Fonctions temporelles FUNCTION('MONTH', ...) & FUNCTION('YEAR', ...)
    @Operation(summary = "Réservations du mois en cours via FUNCTION() (JPQL)", description = "Retourne les réservations démarrant durant le mois et l'année courants")
    @GetMapping("/jpql/mois-courant")
    public List<Reservation> findReservationsOfCurrentMonth() {
        return reservationService.findReservationsOfCurrentMonth();
    }
}
