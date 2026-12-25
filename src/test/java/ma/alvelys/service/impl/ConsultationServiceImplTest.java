package ma.alvelys.service.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Vérifie les règles métier de la Partie 2 sans base de données (faux repository en mémoire). */
class ConsultationServiceImplTest {

    private ConsultationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ConsultationServiceImpl(new ConsultationRepositoryEnMemoire());
    }

    @Test
    void creeUneConsultationAvecStatutBrouillonParDefaut() {
        var consultation = new Consultation(1L, 2L, null, null);

        var creee = service.creer(consultation);

        assertNotNull(creee.getId());
        assertEquals(StatutConsultation.BROUILLON, creee.getStatut());
        assertNotNull(creee.getDateConsultation());
        assertEquals(1, service.lister().size());
    }

    @Test
    void refuseUnIdentifiantPatientInvalide() {
        var consultation = new Consultation(0L, 2L, null, StatutConsultation.BROUILLON);

        var erreur = assertThrows(ValidationException.class, () -> service.creer(consultation));

        assertTrue(erreur.getFieldErrors().containsKey("patientId"));
    }

    @Test
    void refuseUnDentisteManquant() {
        var consultation = new Consultation(1L, null, null, StatutConsultation.BROUILLON);

        var erreur = assertThrows(ValidationException.class, () -> service.creer(consultation));

        assertTrue(erreur.getFieldErrors().containsKey("dentisteId"));
    }

    @Test
    void clotureUneConsultationEtRefuseLaSecondeCloture() {
        var creee = service.creer(new Consultation(1L, 2L, null, StatutConsultation.BROUILLON));

        var cloturee = service.cloturer(creee.getId());

        assertEquals(StatutConsultation.CLOTUREE, cloturee.getStatut());
        assertThrows(BusinessException.class, () -> service.cloturer(creee.getId()));
    }

    @Test
    void refuseDeSupprimerUneConsultationInconnue() {
        assertThrows(BusinessException.class, () -> service.supprimer(999L));
    }

    @Test
    void filtreParPatientEtParStatut() {
        service.creer(new Consultation(1L, 2L, null, StatutConsultation.BROUILLON));
        service.creer(new Consultation(1L, 3L, null, StatutConsultation.CLOTUREE));
        service.creer(new Consultation(4L, 2L, null, StatutConsultation.BROUILLON));

        assertEquals(2, service.listerParPatient(1L).size());
        assertEquals(2, service.listerParStatut(StatutConsultation.BROUILLON).size());
    }

    // ------------------------------------------------------------------ faux repository

    private static final class ConsultationRepositoryEnMemoire implements ConsultationRepository {

        private final Map<Long, Consultation> consultations = new LinkedHashMap<>();
        private final AtomicLong compteur = new AtomicLong();

        @Override
        public List<Consultation> findAll() {
            return new ArrayList<>(consultations.values());
        }

        @Override
        public Optional<Consultation> findById(Long id) {
            return Optional.ofNullable(consultations.get(id));
        }

        @Override
        public Consultation save(Consultation consultation) {
            consultation.setId(compteur.incrementAndGet());
            consultations.put(consultation.getId(), consultation);
            return consultation;
        }

        @Override
        public boolean update(Consultation consultation) {
            if (consultation.getId() == null || !consultations.containsKey(consultation.getId())) {
                return false;
            }
            consultations.put(consultation.getId(), consultation);
            return true;
        }

        @Override
        public boolean deleteById(Long id) {
            return consultations.remove(id) != null;
        }

        @Override
        public List<Consultation> findByPatientId(Long patientId) {
            return consultations.values().stream()
                    .filter(c -> patientId.equals(c.getPatientId()))
                    .toList();
        }

        @Override
        public List<Consultation> findByStatut(StatutConsultation statut) {
            return consultations.values().stream()
                    .filter(c -> statut == c.getStatut())
                    .toList();
        }
    }
}
