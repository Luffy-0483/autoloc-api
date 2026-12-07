package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    // Scénario 4 : Rechercher les agences situées dans une ville donnée
    List<Agence> findByVille(String ville);

    List<Agence> findByNomContainingIgnoreCase(String nom);

    // Scénario 7 : Rechercher les agences dont le nom se termine par une chaîne saisie
    List<Agence> findByNomEndingWithIgnoreCase(String suffixe);
}
