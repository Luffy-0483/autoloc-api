package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.VehiculeServiceImpl;
import tn.esprit.autoloc.service.journalisation.JournalisationService;
import tn.esprit.autoloc.service.validation.VehiculeValidator;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Scénarios 2 & 3 : Affectation d'un véhicule neuf à une agence et gestion des équipements (@ManyToMany)")
class VehiculeAffectationScenarioTest {

    @Mock
    private VehiculeRepository vehiculeRepository;

    @Mock
    private AgenceRepository agenceRepository;

    @Mock
    private EquipementRepository equipementRepository;

    @Mock
    private JournalisationService journalisationService;

    private VehiculeValidator vehiculeValidator;
    private VehiculeServiceImpl vehiculeService;

    @BeforeEach
    void setUp() {
        vehiculeValidator = new VehiculeValidator();
        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository,
                agenceRepository,
                equipementRepository,
                vehiculeValidator,
                journalisationService
        );
    }

    // =========================================================================
    // SCÉNARIO 2 : Véhicule neuf rattaché à l'agence de Sfax
    // =========================================================================

    @Test
    @DisplayName("Scénario 2 : Rattachage d'un véhicule neuf à l'agence de Sfax")
    void testAffecterVehiculeNeufASfax() {
        Agence agenceSfax = new Agence();
        agenceSfax.setIdAgence(3L);
        agenceSfax.setNom("Agence Sfax");
        agenceSfax.setVille("Sfax");

        Vehicule vehiculeNeuf = new Vehicule();
        vehiculeNeuf.setIdVehicule(100L);
        vehiculeNeuf.setImmatriculation("245-TUN-7890");
        vehiculeNeuf.setMarque("Peugeot");
        vehiculeNeuf.setModele("208");
        vehiculeNeuf.setTarifJournalier(new BigDecimal("110.00"));
        vehiculeNeuf.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeNeuf.setAgence(null);

        when(vehiculeRepository.findById(100L)).thenReturn(Optional.of(vehiculeNeuf));
        when(agenceRepository.findById(3L)).thenReturn(Optional.of(agenceSfax));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule resultat = vehiculeService.affecterVehicule(100L, 3L);

        assertNotNull(resultat);
        assertNotNull(resultat.getAgence());
        assertEquals(3L, resultat.getAgence().getIdAgence());
        assertEquals("Agence Sfax", resultat.getAgence().getNom());
        verify(journalisationService, times(1)).journaliser(contains("Affectation du véhicule 100"));
        verify(vehiculeRepository, times(1)).save(vehiculeNeuf);
    }

    // =========================================================================
    // SCÉNARIO 3 : Installation puis retrait d'un siège bébé (@ManyToMany)
    // =========================================================================

    @Test
    @DisplayName("Scénario 3 : L'agent installe un siège bébé sur le véhicule demandé")
    void testAffecterEquipementSiegeBebe() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(100L);
        vehicule.setImmatriculation("245-TUN-7890");
        vehicule.setEquipements(new ArrayList<>());

        Equipement siegeBebe = new Equipement();
        siegeBebe.setIdEquipement(5L);
        siegeBebe.setLibelle("Siège Bébé Isofix");

        when(vehiculeRepository.findById(100L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(siegeBebe));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule resultat = vehiculeService.affecterEquipement(100L, 5L);

        assertNotNull(resultat);
        assertNotNull(resultat.getEquipements());
        assertEquals(1, resultat.getEquipements().size());
        assertEquals("Siège Bébé Isofix", resultat.getEquipements().get(0).getLibelle());
        verify(journalisationService, times(1)).journaliser(contains("Installation de l'équipement 5"));
        verify(vehiculeRepository, times(1)).save(vehicule);
    }

    @Test
    @DisplayName("Scénario 3 : L'affectation multiple du même équipement ne crée pas de doublon")
    void testAffecterEquipementDejaPresent() {
        Equipement siegeBebe = new Equipement();
        siegeBebe.setIdEquipement(5L);
        siegeBebe.setLibelle("Siège Bébé Isofix");

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(100L);
        ArrayList<Equipement> equipements = new ArrayList<>();
        equipements.add(siegeBebe);
        vehicule.setEquipements(equipements);

        when(vehiculeRepository.findById(100L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(siegeBebe));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule resultat = vehiculeService.affecterEquipement(100L, 5L);

        assertEquals(1, resultat.getEquipements().size(), "L'équipement ne doit pas être dupliqué");
    }

    @Test
    @DisplayName("Scénario 3 : L'agent retire le siège bébé au retour du véhicule")
    void testDesaffecterEquipementSiegeBebe() {
        Equipement siegeBebe = new Equipement();
        siegeBebe.setIdEquipement(5L);
        siegeBebe.setLibelle("Siège Bébé Isofix");

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(100L);
        ArrayList<Equipement> equipements = new ArrayList<>();
        equipements.add(siegeBebe);
        vehicule.setEquipements(equipements);

        when(vehiculeRepository.findById(100L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(siegeBebe));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule resultat = vehiculeService.desaffecterEquipement(100L, 5L);

        assertNotNull(resultat);
        assertTrue(resultat.getEquipements().isEmpty(), "Le siège bébé doit être retiré de la liste des équipements");
        verify(journalisationService, times(1)).journaliser(contains("Retrait de l'équipement 5"));
        verify(vehiculeRepository, times(1)).save(vehicule);
    }

    @Test
    @DisplayName("Erreur si le véhicule ou l'équipement est introuvable")
    void testEquipementOuVehiculeIntrouvable() {
        when(vehiculeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehiculeService.affecterEquipement(999L, 5L));
        assertThrows(ResourceNotFoundException.class, () -> vehiculeService.desaffecterEquipement(999L, 5L));
    }
}
