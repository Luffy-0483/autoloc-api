package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Equipement;

import java.util.Optional;

@Repository
public interface EquipementRepository extends JpaRepository<Equipement, Long> {

    Optional<Equipement> findByLibelle(String libelle);

    boolean existsByLibelle(String libelle);

    // Cours JPQL / Native Query : INSERT obligatoire en Native Query
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "INSERT INTO equipement(libelle) VALUES (:libelle)", nativeQuery = true)
    int insertEquipementNative(@Param("libelle") String libelle);
}
