package tn.esprit.autoloc.web.dto;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * DTO de projection JPQL pour les fonctions d'agrégation (COUNT, AVG, MAX, MIN).
 */
@Getter
public class VehiculeStatsDTO {

    private final Long totalVehicules;
    private final Double tarifMoyen;
    private final BigDecimal tarifMax;
    private final BigDecimal tarifMin;

    public VehiculeStatsDTO(Long totalVehicules, Double tarifMoyen, BigDecimal tarifMax, BigDecimal tarifMin) {
        this.totalVehicules = totalVehicules;
        this.tarifMoyen = tarifMoyen;
        this.tarifMax = tarifMax;
        this.tarifMin = tarifMin;
    }
}
