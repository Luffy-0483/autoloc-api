package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.CategorieTarifMoyenDTO;
import tn.esprit.autoloc.web.dto.VehiculeStatsDTO;
import tn.esprit.autoloc.web.dto.VehiculeTarifDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    boolean existsByImmatriculation(String immatriculation);

    // Scénario 1 : Rechercher tous les véhicules ayant une marque précise
    List<Vehicule> findByMarque(String marque);

    // Scénario 2 : Rechercher tous les véhicules d'une catégorie donnée
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // Scénario 3 : Rechercher les véhicules ayant un statut DISPONIBLE (ou statut donné)
    List<Vehicule> findByStatut(StatutVehicule statut);

    List<Vehicule> findByAgenceIdAgence(Long idAgence);

    List<Vehicule> findByAgenceIdAgenceAndStatut(Long idAgence, StatutVehicule statut);

    // Scénario 5 : Rechercher les véhicules dont la marque contient une chaîne saisie
    List<Vehicule> findByMarqueContainingIgnoreCase(String marque);

    // Scénario 6 : Rechercher les véhicules dont le modèle commence par une chaîne saisie
    List<Vehicule> findByModeleStartingWithIgnoreCase(String modele);

    // Scénario 8 : Rechercher les véhicules dont le tarif est supérieur à un montant donné (ex: 100 DT)
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    // Scénario 9 : Rechercher les véhicules dont le tarif est inférieur à un montant donné (ex: 50 DT)
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    // Scénario 10 : Rechercher les véhicules dont le tarif est supérieur ou égal à un montant donné (ex: 80 DT)
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    // Scénario 11 : Rechercher les véhicules d'une marque donnée ET ayant un statut donné (ex: DISPONIBLE)
    List<Vehicule> findByMarqueAndStatut(String marque, StatutVehicule statut);

    // Scénario 12 : Rechercher les véhicules appartenant à une catégorie OU une autre (ex: SUV OU BERLINE)
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);

    // Scénario 13 : Rechercher les véhicules d'une marque donnée ET dont le tarif est inférieur à un montant (ex: 100 DT)
    List<Vehicule> findByMarqueAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    // Scénario 17 : Afficher les véhicules disponibles classés par tarif croissant
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    // Scénario 18 : Afficher les véhicules classés par tarif décroissant
    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    // ==================== ATELIER & COURS SPRING DATA JPA - JPQL ====================

    // Atelier JPQL 1 : Afficher les véhicules appartenant à une agence donnée
    @Query("SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
    List<Vehicule> getVehiculesByAgence(@Param("idAgence") Long idAgence);

    // Atelier JPQL 3 : Compter le nombre de véhicules de chaque agence (GROUP BY)
    @Query("SELECT a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom")
    List<Object[]> countVehiculesByAgence();

    // Cours JPQL : Projection DTO avec jointure (SELECT NEW ... JOIN)
    @Query("SELECT new tn.esprit.autoloc.web.dto.VehiculeTarifDTO(v.immatriculation, v.marque, v.modele, v.tarifJournalier, a.nom) " +
           "FROM Vehicule v JOIN v.agence a ORDER BY v.tarifJournalier ASC")
    List<VehiculeTarifDTO> findVehiculesTarifWithAgence();

    // Cours JPQL : Requête imbriquée (Subquery) + ORDER BY
    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) " +
           "ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findVehiculesAboveAverageTarif();

    // Cours JPQL : MEMBER OF sur relation @ManyToMany (Vehicule <-> Equipement)
    @Query("SELECT v FROM Vehicule v WHERE :equipement MEMBER OF v.equipements")
    List<Vehicule> findVehiculesByEquipement(@Param("equipement") Equipement equipement);

    // Cours JPQL : Fonctions d'agrégation (COUNT, AVG, MAX, MIN) dans un DTO
    @Query("SELECT new tn.esprit.autoloc.web.dto.VehiculeStatsDTO(COUNT(v), AVG(v.tarifJournalier), MAX(v.tarifJournalier), MIN(v.tarifJournalier)) " +
           "FROM Vehicule v")
    VehiculeStatsDTO getVehiculeStats();

    // Cours JPQL : GROUP BY & HAVING avec DTO
    @Query("SELECT new tn.esprit.autoloc.web.dto.CategorieTarifMoyenDTO(v.categorie, AVG(v.tarifJournalier)) " +
           "FROM Vehicule v GROUP BY v.categorie HAVING AVG(v.tarifJournalier) > :seuil")
    List<CategorieTarifMoyenDTO> findCategoriesWithHighAverageTarif(@Param("seuil") Double seuil);

    // Cours JPQL : UPDATE avec @Modifying
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Vehicule v SET v.statut = :statut WHERE v.idVehicule = :idVehicule")
    int updateStatutVehicule(@Param("statut") StatutVehicule statut, @Param("idVehicule") Long idVehicule);
}
