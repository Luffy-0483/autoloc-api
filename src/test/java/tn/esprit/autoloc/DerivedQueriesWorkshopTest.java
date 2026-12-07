package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.AgenceRestController;
import tn.esprit.autoloc.web.controller.MaintenanceRestController;
import tn.esprit.autoloc.web.controller.ReservationRestController;
import tn.esprit.autoloc.web.controller.VehiculeRestController;
import tn.esprit.autoloc.web.exception.GlobalExceptionHandler;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@DisplayName("Atelier Spring Data JPA - Validation des 18 Scénarios (Repository -> Service -> Controller)")
class DerivedQueriesWorkshopTest {

    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private AgenceRepository agenceRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private IVehiculeService vehiculeService;
    @Autowired
    private IAgenceService agenceService;
    @Autowired
    private IReservationService reservationService;
    @Autowired
    private IMaintenanceService maintenanceService;

    @Autowired
    private VehiculeRestController vehiculeRestController;
    @Autowired
    private AgenceRestController agenceRestController;
    @Autowired
    private ReservationRestController reservationRestController;
    @Autowired
    private MaintenanceRestController maintenanceRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                vehiculeRestController,
                agenceRestController,
                reservationRestController,
                maintenanceRestController
        ).setControllerAdvice(new GlobalExceptionHandler()).build();

        maintenanceRepository.deleteAll();
        reservationRepository.deleteAll();
        vehiculeRepository.deleteAll();
        agenceRepository.deleteAll();

        // Véhicules de test
        vehiculeRepository.save(createVehicule("100-TUN-1", "Renault", "Clio 5", CategorieVehicule.CITADINE, new BigDecimal("45.00"), StatutVehicule.DISPONIBLE));
        vehiculeRepository.save(createVehicule("100-TUN-2", "Renault", "Captur", CategorieVehicule.SUV, new BigDecimal("95.00"), StatutVehicule.LOUE));
        vehiculeRepository.save(createVehicule("100-TUN-3", "Peugeot", "3008", CategorieVehicule.SUV, new BigDecimal("140.00"), StatutVehicule.DISPONIBLE));
        vehiculeRepository.save(createVehicule("100-TUN-4", "Mercedes", "Classe C", CategorieVehicule.BERLINE, new BigDecimal("220.00"), StatutVehicule.DISPONIBLE));
        vehiculeRepository.save(createVehicule("100-TUN-5", "Dacia", "Sandero", CategorieVehicule.CITADINE, new BigDecimal("80.00"), StatutVehicule.MAINTENANCE));

        // Agences de test
        agenceRepository.save(createAgence("AutoLoc Tunis Nord", "Tunis", "Lac 2", "71000001"));
        agenceRepository.save(createAgence("AutoLoc Sfax Centre", "Sfax", "Avenue Habib Bourguiba", "74000002"));
        agenceRepository.save(createAgence("AutoLoc Ariana Nord", "Ariana", "Ennasr", "71000003"));

        // Réservations de test
        reservationRepository.save(createReservation(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 15), StatutReservation.TERMINEE));
        reservationRepository.save(createReservation(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 10), StatutReservation.CONFIRMEE));
        reservationRepository.save(createReservation(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 20), StatutReservation.EN_ATTENTE));

        // Maintenances de test
        maintenanceRepository.save(createMaintenance(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 10), "Vidange complète"));
        maintenanceRepository.save(createMaintenance(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 18), "Changement pneus"));
        maintenanceRepository.save(createMaintenance(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 25), "Révision générale"));
    }

    private Vehicule createVehicule(String immat, String marque, String modele, CategorieVehicule cat, BigDecimal tarif, StatutVehicule statut) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(cat);
        v.setTarifJournalier(tarif);
        v.setStatut(statut);
        return v;
    }

    private Agence createAgence(String nom, String ville, String adresse, String tel) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse(adresse);
        a.setTelephone(tel);
        return a;
    }

    private Reservation createReservation(LocalDate debut, LocalDate fin, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        return r;
    }

    private Maintenance createMaintenance(LocalDate debut, LocalDate fin, String desc) {
        Maintenance m = new Maintenance();
        m.setDateDebut(debut);
        m.setDateFin(fin);
        m.setDescription(desc);
        return m;
    }

    // ==================== PARTIE I — RECHERCHES SIMPLES ====================

    @Test
    @DisplayName("Scénarios 1, 2, 3, 4 : Recherches simples (Service + Controller REST)")
    void testPartieIRecherchesSimples() throws Exception {
        // Scénario 1 : marque précise
        List<Vehicule> renaults = vehiculeService.findByMarque("Renault");
        assertEquals(2, renaults.size());
        mockMvc.perform(get("/vehicule/par-marque").param("marque", "Renault"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 2 : catégorie donnée
        List<Vehicule> suvs = vehiculeService.findByCategorie(CategorieVehicule.SUV);
        assertEquals(2, suvs.size());
        mockMvc.perform(get("/vehicule/par-categorie").param("categorie", "SUV"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 3 : statut DISPONIBLE
        List<Vehicule> dispos = vehiculeService.findVehiculesDisponibles();
        assertEquals(3, dispos.size());
        mockMvc.perform(get("/vehicule/disponibles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // Scénario 4 : agences dans une ville donnée
        List<Agence> agencesSfax = agenceService.findByVille("Sfax");
        assertEquals(1, agencesSfax.size());
        assertEquals("AutoLoc Sfax Centre", agencesSfax.get(0).getNom());
        mockMvc.perform(get("/agence/par-ville").param("ville", "Sfax"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ville", is("Sfax")));
    }

    // ==================== PARTIE II — RECHERCHES PARTIELLES ====================

    @Test
    @DisplayName("Scénarios 5, 6, 7 : Recherches partielles (Containing, StartingWith, EndingWith)")
    void testPartieIIRecherchesPartielles() throws Exception {
        // Scénario 5 : marque contient "nau"
        List<Vehicule> contientNau = vehiculeService.findByMarqueContaining("nau");
        assertEquals(2, contientNau.size());
        mockMvc.perform(get("/vehicule/marque-contient").param("marque", "nau"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 6 : modèle commence par "Cli"
        List<Vehicule> commenceCli = vehiculeService.findByModeleStartingWith("cli");
        assertEquals(1, commenceCli.size());
        assertEquals("Clio 5", commenceCli.get(0).getModele());
        mockMvc.perform(get("/vehicule/modele-commence-par").param("prefixe", "Cli"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].modele", is("Clio 5")));

        // Scénario 7 : nom d'agence se termine par "Nord"
        List<Agence> termineNord = agenceService.findByNomEndingWith("nord");
        assertEquals(2, termineNord.size());
        mockMvc.perform(get("/agence/nom-termine-par").param("suffixe", "Nord"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ==================== PARTIE III — COMPARAISONS NUMÉRIQUES ====================

    @Test
    @DisplayName("Scénarios 8, 9, 10 : Comparaisons numériques sur tarifJournalier")
    void testPartieIIIComparaisonsNumeriques() throws Exception {
        // Scénario 8 : tarif > 100 DT (140, 220)
        List<Vehicule> sup100 = vehiculeService.findByTarifGreaterThan(new BigDecimal("100"));
        assertEquals(2, sup100.size());
        mockMvc.perform(get("/vehicule/tarif-superieur").param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 9 : tarif < 50 DT (45)
        List<Vehicule> inf50 = vehiculeService.findByTarifLessThan(new BigDecimal("50"));
        assertEquals(1, inf50.size());
        assertEquals("Clio 5", inf50.get(0).getModele());
        mockMvc.perform(get("/vehicule/tarif-inferieur").param("tarif", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].modele", is("Clio 5")));

        // Scénario 10 : tarif >= 80 DT (80, 95, 140, 220)
        List<Vehicule> supEgal80 = vehiculeService.findByTarifGreaterThanEqual(new BigDecimal("80"));
        assertEquals(4, supEgal80.size());
        mockMvc.perform(get("/vehicule/tarif-superieur-egal").param("tarif", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    // ==================== PARTIE IV — COMBINAISON DE CRITÈRES ====================

    @Test
    @DisplayName("Scénarios 11, 12, 13 : Combinaison de critères (And, Or)")
    void testPartieIVCombinaisonCriteres() throws Exception {
        // Scénario 11 : marque "Renault" ET statut DISPONIBLE (Clio 5 uniquement, Captur est LOUE)
        List<Vehicule> renaultDispo = vehiculeService.findByMarqueAndStatutDisponible("Renault");
        assertEquals(1, renaultDispo.size());
        assertEquals("Clio 5", renaultDispo.get(0).getModele());
        mockMvc.perform(get("/vehicule/marque-disponibles").param("marque", "Renault"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].modele", is("Clio 5")));

        // Scénario 12 : catégorie SUV OU BERLINE (Captur, 3008, Classe C -> 3 véhicules)
        List<Vehicule> suvOuBerline = vehiculeService.findByCategorieOrCategorie(CategorieVehicule.SUV, CategorieVehicule.BERLINE);
        assertEquals(3, suvOuBerline.size());
        mockMvc.perform(get("/vehicule/categories-ou").param("cat1", "SUV").param("cat2", "BERLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // Scénario 13 : marque "Renault" ET tarif < 100 DT (Clio 5 à 45 et Captur à 95 -> 2 véhicules)
        List<Vehicule> renaultInf100 = vehiculeService.findByMarqueAndTarifLessThan("Renault", new BigDecimal("100"));
        assertEquals(2, renaultInf100.size());
        mockMvc.perform(get("/vehicule/marque-tarif-inferieur").param("marque", "Renault").param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ==================== PARTIE V — DATES, NULLS ET BOOLÉENS ====================

    @Test
    @DisplayName("Scénarios 14, 15, 16 : Requêtes temporelles (After, Before, Between)")
    void testPartieVDates() throws Exception {
        // Scénario 14 : dateDebut postérieure à 2026-06-01 (2026-07-01 et 2026-11-05 -> 2 réservations)
        List<Reservation> apresJuin = reservationService.findByDateDebutAfter(LocalDate.of(2026, 6, 1));
        assertEquals(2, apresJuin.size());
        mockMvc.perform(get("/reservation/date-debut-apres").param("date", "2026-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 15 : dateFin antérieure à 2026-08-01 (2026-03-15 et 2026-07-10 -> 2 réservations)
        List<Reservation> avantAout = reservationService.findByDateFinBefore(LocalDate.of(2026, 8, 1));
        assertEquals(2, avantAout.size());
        mockMvc.perform(get("/reservation/date-fin-avant").param("date", "2026-08-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Scénario 16 : maintenances dont dateFin entre 2026-02-01 et 2026-06-01 (2026-02-10 et 2026-05-18 -> 2 maintenances)
        List<Maintenance> entreFevJuin = maintenanceService.findByDateFinBetween(
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 6, 1));
        assertEquals(2, entreFevJuin.size());
        mockMvc.perform(get("/maintenance/date-fin-entre")
                        .param("dateDebut", "2026-02-01")
                        .param("dateFin", "2026-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ==================== PARTIE VI — TRI DES RÉSULTATS ====================

    @Test
    @DisplayName("Scénarios 17, 18 : Tri croissant (Asc) et décroissant (Desc)")
    void testPartieVITri() throws Exception {
        // Scénario 17 : disponibles classés par tarif croissant (45.00 -> 140.00 -> 220.00)
        List<Vehicule> disposAsc = vehiculeService.findVehiculesDisponiblesOrderByTarifAsc();
        assertEquals(3, disposAsc.size());
        assertEquals(new BigDecimal("45.00"), disposAsc.get(0).getTarifJournalier());
        assertEquals(new BigDecimal("140.00"), disposAsc.get(1).getTarifJournalier());
        assertEquals(new BigDecimal("220.00"), disposAsc.get(2).getTarifJournalier());
        mockMvc.perform(get("/vehicule/disponibles-tries-croissant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier", is(45.0)))
                .andExpect(jsonPath("$[2].tarifJournalier", is(220.0)));

        // Scénario 18 : tous véhicules classés par tarif décroissant (220 -> 140 -> 95 -> 80 -> 45)
        List<Vehicule> allDesc = vehiculeService.findAllOrderByTarifDesc();
        assertEquals(5, allDesc.size());
        assertEquals(new BigDecimal("220.00"), allDesc.get(0).getTarifJournalier());
        assertEquals(new BigDecimal("45.00"), allDesc.get(4).getTarifJournalier());
        mockMvc.perform(get("/vehicule/tries-tarif-decroissant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier", is(220.0)))
                .andExpect(jsonPath("$[4].tarifJournalier", is(45.0)));
    }
}
