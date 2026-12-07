package tn.esprit.autoloc.web.dto;

import lombok.Getter;
import tn.esprit.autoloc.domain.CategorieVehicule;

/**
 * DTO de projection JPQL pour GROUP BY & HAVING sur la catégorie de véhicule.
 */
@Getter
public class CategorieTarifMoyenDTO {

    private final CategorieVehicule categorie;
    private final Double tarifMoyen;

    public CategorieTarifMoyenDTO(CategorieVehicule categorie, Double tarifMoyen) {
        this.categorie = categorie;
        this.tarifMoyen = tarifMoyen;
    }
}
