package tn.esprit.autoloc;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.controller.EquipementRestController;
import tn.esprit.autoloc.web.controller.ReservationRestController;
import tn.esprit.autoloc.web.controller.VehiculeRestController;
import tn.esprit.autoloc.web.dto.CategorieTarifMoyenDTO;
import tn.esprit.autoloc.web.dto.VehiculeStatsDTO;
import tn.esprit.autoloc.web.dto.VehiculeTarifDTO;
import tn.esprit.autoloc.web.exception.GlobalExceptionHandler;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@DisplayName("Atelier & Cours Spring Data JPA (JPQL) - Tests complets")
class JpqlWorkshopAndCourseTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private AgenceRepository agenceRepository;
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private EquipementRepository equipementRepository;
    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private IVehiculeService vehiculeService;
    @Autowired
    private IReservationService reservationService;
    @Autowired
    private IEquipementService equipementService;

    @Autowired
    private VehiculeRestController vehiculeRestController;
    @Autowired
    private ReservationRestController reservationRestController;
    @Autowired
    private EquipementRestController equipementRestController;

    private MockMvc mockMvc;

    private Agence agenceTunis;
    private Agence agenceSfax;
    private Agence agenceSousse;
    private Client client1;
    private Client client2;
    private Vehicule v1;
    private Vehicule v2;
    private Vehicule v3;
    private Equipement siegeBebe;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                vehiculeRestController,
                reservationRestController,
                equipementRestController
        ).setControllerAdvice(new GlobalExceptionHandler()).build();

        maintenanceRepository.deleteAll();
        reservationRepository.deleteAll();
        vehiculeRepository.deleteAll();
        equipementRepository.deleteAll();
        clientRepository.deleteAll();
        agenceRepository.deleteAll();

        // 1. Agences
        agenceTunis = agenceRepository.save(new Agence(null, "Agence Tunis", "Tunis", "Centre Urbain", "71000001", null, null));
        agenceSfax = agenceRepository.save(new Agence(null, "Agence Sfax", "Sfax", "Route Gremda", "74000002", null, null));
        agenceSousse = agenceRepository.save(new Agence(null, "Agence Sousse", "Sousse", "Kantaoui", "73000003", null, null));

        // 2. Equipement
        siegeBebe = equipementRepository.save(new Equipement(null, "Siège Bébé", null));

        // 3. Véhicules (2 à Tunis, 1 à Sfax, 0 à Sousse)
        v1 = new Vehicule(null, "JPQL-TUN-1", "Renault", "Clio 5", CategorieVehicule.CITADINE, new BigDecimal("60.00"), StatutVehicule.DISPONIBLE, agenceTunis, null, null, List.of(siegeBebe));
        v2 = new Vehicule(null, "JPQL-TUN-2", "Peugeot", "3008", CategorieVehicule.SUV, new BigDecimal("140.00"), StatutVehicule.DISPONIBLE, agenceTunis, null, null, null);
        v3 = new Vehicule(null, "JPQL-TUN-3", "Mercedes", "Classe C", CategorieVehicule.BERLINE, new BigDecimal("220.00"), StatutVehicule.LOUE, agenceSfax, null, null, List.of(siegeBebe));

        v1 = vehiculeRepository.save(v1);
        v2 = vehiculeRepository.save(v2);
        v3 = vehiculeRepository.save(v3);

        // 4. Clients
        client1 = clientRepository.save(new Client(null, "Ben Ali", "Sami", "sami@autoloc.tn", "20000001", "PERM001", LocalDate.now().minusYears(1), null));
        client2 = clientRepository.save(new Client(null, "Trabelsi", "Amine", "amine@autoloc.tn", "20000002", "PERM002", LocalDate.now().minusMonths(2), null));

        // 5. Réservations (2 pour client1, 1 pour client2)
        // Une réservation ce mois-ci (dans le futur proche ou même mois) et une future
        LocalDate aujourdhui = LocalDate.now();
        Reservation r1 = new Reservation(null, aujourdhui.plusDays(1), aujourdhui.plusDays(4), StatutReservation.CONFIRMEE, client1, v1, null);
        Reservation r2 = new Reservation(null, aujourdhui.plusMonths(2), aujourdhui.plusMonths(2).plusDays(5), StatutReservation.EN_ATTENTE, client1, v2, null);
        Reservation r3 = new Reservation(null, aujourdhui.minusMonths(2), aujourdhui.minusMonths(2).plusDays(3), StatutReservation.TERMINEE, client2, v3, null);

        reservationRepository.saveAll(List.of(r1, r2, r3));

        entityManager.flush();
        entityManager.clear();
    }

    // ==================== ATELIER JPQL (4 TÂCHES DEMANDÉES) ====================

    @Test
    @DisplayName("Atelier 1 & 2 : getVehiculesByAgence & getReservationsByClient via JPQL")
    void testAtelier1Et2SelectionsAvecParametre() throws Exception {
        // 1. Afficher les véhicules appartenant à une agence donnée (Tunis = 2)
        List<Vehicule> vehiculesTunis = vehiculeService.getVehiculesByAgence(agenceTunis.getIdAgence());
        assertEquals(2, vehiculesTunis.size());
        mockMvc.perform(get("/vehicule/jpql/par-agence/{id}", agenceTunis.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // 2. Afficher les réservations effectuées par un client (client1 = 2)
        List<Reservation> resClient1 = reservationService.getReservationsByClient(client1.getIdClient());
        assertEquals(2, resClient1.size());
        mockMvc.perform(get("/reservation/jpql/par-client/{id}", client1.getIdClient()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Atelier 3 & 4 : countVehiculesByAgence & countReservationsByClient via JPQL GROUP BY")
    void testAtelier3Et4ComptagesGroupBy() throws Exception {
        // 3. Compter le nombre de véhicules de chaque agence
        List<Object[]> countsParAgence = vehiculeService.countVehiculesByAgence();
        assertEquals(3, countsParAgence.size());
        assertTrue(countsParAgence.stream().anyMatch(row -> "Agence Tunis".equals(row[0]) && Long.valueOf(2L).equals(row[1])));
        assertTrue(countsParAgence.stream().anyMatch(row -> "Agence Sfax".equals(row[0]) && Long.valueOf(1L).equals(row[1])));
        assertTrue(countsParAgence.stream().anyMatch(row -> "Agence Sousse".equals(row[0]) && Long.valueOf(0L).equals(row[1])));

        mockMvc.perform(get("/vehicule/jpql/count-par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // 4. Compter le nombre de réservations effectuées par chaque client
        List<Object[]> countsParClient = reservationService.countReservationsByClient();
        assertEquals(2, countsParClient.size());
        assertTrue(countsParClient.stream().anyMatch(row -> "Ben Ali".equals(row[0]) && Long.valueOf(2L).equals(row[1])));
        assertTrue(countsParClient.stream().anyMatch(row -> "Trabelsi".equals(row[0]) && Long.valueOf(1L).equals(row[1])));

        mockMvc.perform(get("/reservation/jpql/count-par-client"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // ==================== NOTIONS AVANCÉES DU COURS JPQL ====================

    @Test
    @DisplayName("Cours JPQL : Projection DTO avec JOIN, Requête imbriquée, MEMBER OF, Agrégations et HAVING")
    void testNotionsCoursJpqlSelect() throws Exception {
        // Projection DTO avec JOIN + ORDER BY ASC (60, 140, 220)
        List<VehiculeTarifDTO> dtos = vehiculeService.findVehiculesTarifWithAgence();
        assertEquals(3, dtos.size());
        assertEquals("Agence Tunis", dtos.get(0).getNomAgence());
        assertEquals(new BigDecimal("60.00"), dtos.get(0).getTarifJournalier());
        mockMvc.perform(get("/vehicule/jpql/tarifs-dto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomAgence", is("Agence Tunis")));

        // Requête imbriquée (Moyenne = (60+140+220)/3 = 140.00 -> seul 220 > 140)
        List<Vehicule> aboveAvg = vehiculeService.findVehiculesAboveAverageTarif();
        assertEquals(1, aboveAvg.size());
        assertEquals("Mercedes", aboveAvg.get(0).getMarque());
        mockMvc.perform(get("/vehicule/jpql/au-dessus-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marque", is("Mercedes")));

        // MEMBER OF (@ManyToMany Equipement -> v1 et v3 ont Siège Bébé)
        List<Vehicule> avecSiegeBebe = vehiculeService.findVehiculesByEquipementId(siegeBebe.getIdEquipement());
        assertEquals(2, avecSiegeBebe.size());
        mockMvc.perform(get("/vehicule/jpql/par-equipement/{id}", siegeBebe.getIdEquipement()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Agrégations DTO (COUNT=3, AVG=140.0, MAX=220.00, MIN=60.00)
        VehiculeStatsDTO stats = vehiculeService.getVehiculeStats();
        assertNotNull(stats);
        assertEquals(3L, stats.getTotalVehicules());
        assertEquals(140.0, stats.getTarifMoyen(), 0.01);
        assertEquals(new BigDecimal("220.00"), stats.getTarifMax());
        assertEquals(new BigDecimal("60.00"), stats.getTarifMin());
        mockMvc.perform(get("/vehicule/jpql/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicules", is(3)));

        // GROUP BY & HAVING (seuil > 100 -> SUV=140, BERLINE=220 ; CITADINE=60 exclue)
        List<CategorieTarifMoyenDTO> categories = vehiculeService.findCategoriesWithHighAverageTarif(100.0);
        assertEquals(2, categories.size());
        mockMvc.perform(get("/vehicule/jpql/categories-tarif-eleve").param("seuil", "100.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("Cours JPQL : Fonctions temporelles (CURRENT_DATE, FUNCTION), @Modifying UPDATE et INSERT Native")
    void testNotionsCoursJpqlTemporelEtModifying() throws Exception {
        // CURRENT_DATE : r1 (+1 jour) et r2 (+2 mois) sont à venir -> 2
        List<Reservation> aVenir = reservationService.findUpcomingReservations();
        assertEquals(2, aVenir.size());
        mockMvc.perform(get("/reservation/jpql/a-venir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // FUNCTION('MONTH', ...) & FUNCTION('YEAR', ...) : endpoint fonctionne et retourne 200 OK
        mockMvc.perform(get("/reservation/jpql/mois-courant"))
                .andExpect(status().isOk());

        // @Modifying UPDATE JPQL
        int updated = vehiculeService.updateStatutVehicule(StatutVehicule.MAINTENANCE, v1.getIdVehicule());
        assertEquals(1, updated);
        Vehicule reloaded = vehiculeRepository.findById(v1.getIdVehicule()).orElseThrow();
        assertEquals(StatutVehicule.MAINTENANCE, reloaded.getStatut());

        mockMvc.perform(put("/vehicule/jpql/update-statut/{id}", v2.getIdVehicule()).param("statut", "LOUE"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        // @Modifying INSERT Native Query
        mockMvc.perform(post("/equipement/native/insert").param("libelle", "Coffre de toit"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
        assertTrue(equipementRepository.existsByLibelle("Coffre de toit"));
    }
}
