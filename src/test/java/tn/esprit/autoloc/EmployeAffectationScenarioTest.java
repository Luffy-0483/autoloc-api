package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;
import tn.esprit.autoloc.service.EmployeServiceImpl;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Scénario 1 : Mutation RH d'un employé avec désaffectation puis réaffectation")
class EmployeAffectationScenarioTest {

    @Mock
    private EmployeRepository employeRepository;

    @Mock
    private AgenceRepository agenceRepository;

    private EmployeServiceImpl employeService;

    @BeforeEach
    void setUp() {
        employeService = new EmployeServiceImpl(employeRepository, agenceRepository);
    }

    @Test
    @DisplayName("Scénario 1 : Le service RH désaffecte l'employé de son agence actuelle")
    void testDesaffecterEmploye() {
        Agence agenceSousse = new Agence();
        agenceSousse.setIdAgence(1L);
        agenceSousse.setNom("Agence Sousse");

        Employe employe = new Employe();
        employe.setIdEmploye(10L);
        employe.setNom("Ben Ali");
        employe.setPrenom("Sami");
        employe.setRole(RoleEmploye.AGENT);
        employe.setAgence(agenceSousse);

        when(employeRepository.findById(10L)).thenReturn(Optional.of(employe));
        when(employeRepository.save(any(Employe.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employe resultat = employeService.desaffecterEmploye(10L);

        assertNotNull(resultat);
        assertNull(resultat.getAgence(), "L'employé ne doit plus être rattaché à une agence après désaffectation");
        verify(employeRepository, times(1)).save(employe);
    }

    @Test
    @DisplayName("Scénario 1 : Le service RH mute et affecte l'employé à l'agence de Tunis")
    void testAffecterEmploye() {
        Agence agenceTunis = new Agence();
        agenceTunis.setIdAgence(2L);
        agenceTunis.setNom("Agence Tunis");

        Employe employe = new Employe();
        employe.setIdEmploye(10L);
        employe.setNom("Ben Ali");
        employe.setPrenom("Sami");
        employe.setRole(RoleEmploye.AGENT);
        employe.setAgence(null); // Après désaffectation préalable

        when(employeRepository.findById(10L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agenceTunis));
        when(employeRepository.save(any(Employe.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employe resultat = employeService.affecterEmploye(10L, 2L);

        assertNotNull(resultat);
        assertNotNull(resultat.getAgence());
        assertEquals(2L, resultat.getAgence().getIdAgence());
        assertEquals("Agence Tunis", resultat.getAgence().getNom());
        verify(employeRepository, times(1)).save(employe);
    }

    @Test
    @DisplayName("Désaffecter un employé inexistant doit lever ResourceNotFoundException")
    void testDesaffecterEmployeInexistant() {
        when(employeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeService.desaffecterEmploye(99L));
        verify(employeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Affecter un employé vers une agence inexistante doit lever ResourceNotFoundException")
    void testAffecterEmployeAgenceInexistante() {
        Employe employe = new Employe();
        employe.setIdEmploye(10L);

        when(employeRepository.findById(10L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeService.affecterEmploye(10L, 99L));
        verify(employeRepository, never()).save(any());
    }
}
