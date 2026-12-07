package tn.esprit.autoloc.web.dto;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * DTO de projection JPQL (SELECT NEW avec jointure vers Agence).
 */
@Getter
public class VehiculeTarifDTO {

    private final String immatriculation;
    private final String marque;
    private final String modele;
    private final BigDecimal tarifJournalier;
    private final String nomAgence;

    public VehiculeTarifDTO(String immatriculation, String marque, String modele, BigDecimal tarifJournalier, String nomAgence) {
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.tarifJournalier = tarifJournalier;
        this.nomAgence = nomAgence;
    }
}
