package tn.esprit.autoloc;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.controller.affectation.ManyToManyAffectationController;
import tn.esprit.autoloc.web.controller.affectation.OneToManyAffectationController;
import tn.esprit.autoloc.web.controller.affectation.OneToOneAffectationController;
import tn.esprit.autoloc.web.exception.GlobalExceptionHandler;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@DisplayName("Chapitre 9 - Tests des Controllers Affectation & Désaffectation (OneToOne, OneToMany, ManyToMany)")
class AffectationDesaffectationControllerTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private AgenceRepository agenceRepository;
    @Autowired
    private EmployeRepository employeRepository;
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private ContratRepository contratRepository;
    @Autowired
    private PaiementRepository paiementRepository;
    @Autowired
    private MaintenanceRepository maintenanceRepository;
    @Autowired
    private EquipementRepository equipementRepository;

    @Autowired
    private OneToOneAffectationController oneToOneAffectationController;
    @Autowired
    private OneToManyAffectationController oneToManyAffectationController;
    @Autowired
    private ManyToManyAffectationController manyToManyAffectationController;

    private MockMvc mockMvc;

    private Agence agenceTunis;
    private Agence agenceSfax;
    private Employe employe;
    private Vehicule vehicule;
    private Client client;
    private Reservation reservation;
    private Contrat contrat;
    private Paiement paiement;
    private Maintenance maintenance;
    private Equipement siegeBebe;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                oneToOneAffectationController,
                oneToManyAffectationController,
                manyToManyAffectationController
        ).setControllerAdvice(new GlobalExceptionHandler()).build();

        paiementRepository.deleteAll();
        contratRepository.deleteAll();
        maintenanceRepository.deleteAll();
        reservationRepository.deleteAll();
        vehiculeRepository.deleteAll();
        equipementRepository.deleteAll();
        employeRepository.deleteAll();
        clientRepository.deleteAll();
        agenceRepository.deleteAll();

        agenceTunis = agenceRepository.save(new Agence(null, "Agence Tunis", "Tunis", "Lac 1", "71000001", null, null));
        agenceSfax = agenceRepository.save(new Agence(null, "Agence Sfax", "Sfax", "Gremda", "74000002", null, null));

        employe = employeRepository.save(new Employe(null, "Khelil", "Youssef", RoleEmploye.AGENT, null));

        vehicule = vehiculeRepository.save(new Vehicule(
                null, "300-TN-9999", "Renault", "Clio 5",
                CategorieVehicule.CITADINE, new BigDecimal("85.00"),
                StatutVehicule.DISPONIBLE, null, null, null, null
        ));

        client = clientRepository.save(new Client(
                null, "Mansouri", "Sarra", "sarra@autoloc.tn",
                "22112233", "PERMIS-99", LocalDate.now().minusMonths(6), null
        ));

        reservation = reservationRepository.save(new Reservation(
                null, LocalDate.now().plusDays(2), LocalDate.now().plusDays(5),
                StatutReservation.CONFIRMEE, null, null, null
        ));

        contrat = contratRepository.save(new Contrat(
                null, LocalDate.now(), new BigDecimal("255.00"), true, null, null
        ));

        paiement = paiementRepository.save(new Paiement(
                null, new BigDecimal("255.00"), LocalDate.now(), ModePaiement.CARTE, null
        ));

        maintenance = maintenanceRepository.save(new Maintenance(
                null, LocalDate.now(), LocalDate.now().plusDays(1),
                "Vidange complète", null
        ));

        siegeBebe = equipementRepository.save(new Equipement(null, "Siège Bébé Isofix", null));

        entityManager.flush();
        entityManager.clear();
    }

    // ==================== ONE-TO-ONE ====================

    @Test
    @DisplayName("OneToOne : affecter et désaffecter Contrat <-> Reservation")
    void testOneToOneAffectationEtDesaffectation() throws Exception {
        // 1. Affecter contrat existant à réservation existante
        mockMvc.perform(put("/affectation/one-to-one/contrat-reservation/{idContrat}/{idReservation}",
                        contrat.getIdContrat(), reservation.getIdReservation()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(contrat.getIdContrat()))
                .andExpect(jsonPath("$.reservation.idReservation").value(reservation.getIdReservation()));

        entityManager.flush();
        entityManager.clear();
        Contrat reloaded = contratRepository.findById(contrat.getIdContrat()).orElseThrow();
        assertNotNull(reloaded.getReservation());
        assertEquals(reservation.getIdReservation(), reloaded.getReservation().getIdReservation());

        // 2. Désaffecter contrat de la réservation (sans supprimer les entités)
        mockMvc.perform(put("/affectation/one-to-one/desaffecter-contrat/{idContrat}", contrat.getIdContrat()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").value(contrat.getIdContrat()))
                .andExpect(jsonPath("$.reservation").value(nullValue()));

        entityManager.flush();
        entityManager.clear();
        Contrat afterDesaffect = contratRepository.findById(contrat.getIdContrat()).orElseThrow();
        assertNull(afterDesaffect.getReservation());
        assertTrue(reservationRepository.existsById(reservation.getIdReservation()));
    }

    @Test
    @DisplayName("OneToOne : ajouter Contrat et l'affecter immédiatement à une Réservation")
    void testAjouterContratEtAffecterAReservation() throws Exception {
        String contratJson = """
                {
                  "dateSignature": "2026-12-01",
                  "montantTotal": 420.00,
                  "valide": true
                }
                """;

        mockMvc.perform(post("/affectation/one-to-one/ajouter-contrat-affecter/{idReservation}", reservation.getIdReservation())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contratJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idContrat").isNumber())
                .andExpect(jsonPath("$.reservation.idReservation").value(reservation.getIdReservation()));
    }

    // ==================== ONE-TO-MANY / MANY-TO-ONE ====================

    @Test
    @DisplayName("OneToMany : ajouter une Agence avec ses Employés")
    void testAjouterAgenceAvecEmployes() throws Exception {
        String agenceJson = """
                {
                  "nom": "Agence Sousse",
                  "ville": "Sousse",
                  "adresse": "Boulevard 14 Janvier",
                  "telephone": "73000010",
                  "employes": [
                    { "nom": "Trabelsi", "prenom": "Nidhal", "role": "MANAGER" },
                    { "nom": "Ayari", "prenom": "Ines", "role": "AGENT" }
                  ]
                }
                """;

        mockMvc.perform(post("/affectation/one-to-many/agence-avec-employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(agenceJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Agence Sousse"))
                .andExpect(jsonPath("$.employes", hasSize(2)));
    }

    @Test
    @DisplayName("OneToMany : affecter puis désaffecter Employé <-> Agence (mutation)")
    void testEmployeAgenceAffectationEtDesaffectation() throws Exception {
        // Affecter à Tunis
        mockMvc.perform(put("/affectation/one-to-many/employe-agence/{idEmploye}/{idAgence}",
                        employe.getIdEmploye(), agenceTunis.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agence.idAgence").value(agenceTunis.getIdAgence()));

        // Désaffecter avant mutation
        mockMvc.perform(put("/affectation/one-to-many/desaffecter-employe/{idEmploye}", employe.getIdEmploye()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agence").value(nullValue()));

        // Affecter à Sfax
        mockMvc.perform(put("/affectation/one-to-many/employe-agence/{idEmploye}/{idAgence}",
                        employe.getIdEmploye(), agenceSfax.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agence.idAgence").value(agenceSfax.getIdAgence()));
    }

    @Test
    @DisplayName("OneToMany : affecter et désaffecter Véhicule <-> Agence")
    void testVehiculeAgenceAffectationEtDesaffectation() throws Exception {
        mockMvc.perform(put("/affectation/one-to-many/vehicule-agence/{idVehicule}/{idAgence}",
                        vehicule.getIdVehicule(), agenceSfax.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agence.idAgence").value(agenceSfax.getIdAgence()));

        mockMvc.perform(put("/affectation/one-to-many/desaffecter-vehicule/{idVehicule}", vehicule.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agence").value(nullValue()));
    }

    @Test
    @DisplayName("OneToMany : affecter et désaffecter Maintenance <-> Véhicule")
    void testMaintenanceVehiculeAffectationEtDesaffectation() throws Exception {
        mockMvc.perform(put("/affectation/one-to-many/maintenance-vehicule/{idMaintenance}/{idVehicule}",
                        maintenance.getIdMaintenance(), vehicule.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicule.idVehicule").value(vehicule.getIdVehicule()));

        mockMvc.perform(put("/affectation/one-to-many/desaffecter-maintenance/{idMaintenance}",
                        maintenance.getIdMaintenance()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicule").value(nullValue()));
    }

    @Test
    @DisplayName("OneToMany : affecter et désaffecter Paiement <-> Contrat")
    void testPaiementContratAffectationEtDesaffectation() throws Exception {
        mockMvc.perform(put("/affectation/one-to-many/paiement-contrat/{idPaiement}/{idContrat}",
                        paiement.getIdPaiement(), contrat.getIdContrat()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrat.idContrat").value(contrat.getIdContrat()));

        mockMvc.perform(put("/affectation/one-to-many/desaffecter-paiement/{idPaiement}",
                        paiement.getIdPaiement()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contrat").value(nullValue()));
    }

    @Test
    @DisplayName("OneToMany : affecter et désaffecter Réservation <-> Client & Véhicule")
    void testReservationClientVehiculeAffectationEtDesaffectation() throws Exception {
        mockMvc.perform(put("/affectation/one-to-many/reservation-client-vehicule/{idReservation}/{idClient}/{idVehicule}",
                        reservation.getIdReservation(), client.getIdClient(), vehicule.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client.idClient").value(client.getIdClient()))
                .andExpect(jsonPath("$.vehicule.idVehicule").value(vehicule.getIdVehicule()));

        mockMvc.perform(put("/affectation/one-to-many/desaffecter-reservation/{idReservation}",
                        reservation.getIdReservation()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.client").value(nullValue()))
                .andExpect(jsonPath("$.vehicule").value(nullValue()));
    }

    // ==================== MANY-TO-MANY ====================

    @Test
    @DisplayName("ManyToMany : affecter et désaffecter Équipement <-> Véhicule")
    void testManyToManyVehiculeEquipement() throws Exception {
        // Affecter équipement (idempotent si appelé 2 fois)
        mockMvc.perform(put("/affectation/many-to-many/vehicule-equipement/{idVehicule}/{idEquipement}",
                        vehicule.getIdVehicule(), siegeBebe.getIdEquipement()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipements", hasSize(1)))
                .andExpect(jsonPath("$.equipements[0].idEquipement").value(siegeBebe.getIdEquipement()));

        entityManager.flush();
        entityManager.clear();

        // Désaffecter équipement
        mockMvc.perform(put("/affectation/many-to-many/desaffecter-equipement/{idVehicule}/{idEquipement}",
                        vehicule.getIdVehicule(), siegeBebe.getIdEquipement()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.equipements", hasSize(0)));

        entityManager.flush();
        entityManager.clear();

        // Les deux entités existent toujours en base, seule la table d'association est vidée
        Vehicule reloaded = vehiculeRepository.findById(vehicule.getIdVehicule()).orElseThrow();
        assertTrue(reloaded.getEquipements().isEmpty());
        assertTrue(equipementRepository.existsById(siegeBebe.getIdEquipement()));
    }

    // ==================== ERREURS 404 ====================

    @Test
    @DisplayName("Retourne 404 Not Found lorsque l'identifiant cible est introuvable")
    void testNotFoundOnMissingEntity() throws Exception {
        mockMvc.perform(put("/affectation/one-to-one/desaffecter-contrat/{idContrat}", 999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/affectation/many-to-many/vehicule-equipement/{idVehicule}/{idEquipement}",
                        vehicule.getIdVehicule(), 999999L))
                .andExpect(status().isNotFound());
    }
}
