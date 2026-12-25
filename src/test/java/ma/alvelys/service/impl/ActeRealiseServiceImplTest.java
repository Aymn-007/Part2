package ma.alvelys.service.impl;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import ma.alvelys.domain.Acte;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.repository.api.ActeRealiseRepository;
import ma.alvelys.repository.api.ActeRepository;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Vérifie les règles métier des actes réalisés sans base de données. */
class ActeRealiseServiceImplTest {

    private FakeConsultationRepository consultations;
    private FakeActeRepository actes;
    private ActeRealiseServiceImpl service;

    @BeforeEach
    void setUp() {
        consultations = new FakeConsultationRepository();
        actes = new FakeActeRepository();
        service = new ActeRealiseServiceImpl(new FakeActeRealiseRepository(), consultations, actes);

        consultations.put(consultation(1L, StatutConsultation.BROUILLON));
        consultations.put(consultation(2L, StatutConsultation.CLOTUREE));
        actes.put(acte(1L, "CONS", "Consultation", "200.00", true));
        actes.put(acte(2L, "DETA", "Détartrage", "400.00", false));
    }

    @Test
    void ajouteUnActeAvecLePrixDeReference() {
        var ajoute = service.ajouter(new ActeRealise(1L, 1L, "36", 2, null));

        assertNotNull(ajoute.getId());
        assertEquals(new BigDecimal("200.00"), ajoute.getPrixApplique());
        assertEquals(new BigDecimal("400.00"), ajoute.getMontant());
    }

    @Test
    void refuseUneConsultationCloturee() {
        var acteRealise = new ActeRealise(2L, 1L, null, 1, null);

        assertThrows(BusinessException.class, () -> service.ajouter(acteRealise));
    }

    @Test
    void refuseUnActeInactif() {
        var acteRealise = new ActeRealise(1L, 2L, null, 1, null);

        var erreur = assertThrows(BusinessException.class, () -> service.ajouter(acteRealise));
        assertTrue(erreur.getMessage().contains("n'est plus proposé"));
    }

    @Test
    void refuseUneQuantiteNulle() {
        var acteRealise = new ActeRealise(1L, 1L, null, 0, null);

        var erreur = assertThrows(ValidationException.class, () -> service.ajouter(acteRealise));
        assertTrue(erreur.getFieldErrors().containsKey("quantite"));
    }

    @Test
    void calculeLeTotalDesActesDUneConsultation() {
        service.ajouter(new ActeRealise(1L, 1L, "36", 2, null));
        service.ajouter(new ActeRealise(1L, 1L, "46", 1, new BigDecimal("350.00")));

        assertEquals(new BigDecimal("750.00"), service.total(1L));
    }

    @Test
    void supprimeUnActeRealiseExistant() {
        var ajoute = service.ajouter(new ActeRealise(1L, 1L, null, 1, null));

        service.supprimer(ajoute.getId());

        assertTrue(service.lister().isEmpty());
        assertThrows(BusinessException.class, () -> service.supprimer(ajoute.getId()));
    }

    // ------------------------------------------------------------------ données de test

    private static Consultation consultation(Long id, StatutConsultation statut) {
        var consultation = new Consultation(1L, 2L, LocalDateTime.now(), statut);
        consultation.setId(id);
        return consultation;
    }

    private static Acte acte(Long id, String code, String libelle, String prix, boolean actif) {
        var acte = new Acte(code, libelle, new BigDecimal(prix), actif);
        acte.setId(id);
        return acte;
    }

    // ------------------------------------------------------------------ faux repositories

    private static final class FakeConsultationRepository implements ConsultationRepository {
        private final Map<Long, Consultation> contenu = new LinkedHashMap<>();

        void put(Consultation consultation) {
            contenu.put(consultation.getId(), consultation);
        }

        @Override public List<Consultation> findAll() { return new ArrayList<>(contenu.values()); }
        @Override public Optional<Consultation> findById(Long id) { return Optional.ofNullable(contenu.get(id)); }
        @Override public Consultation save(Consultation entity) { throw new UnsupportedOperationException(); }
        @Override public boolean update(Consultation entity) { throw new UnsupportedOperationException(); }
        @Override public boolean deleteById(Long id) { throw new UnsupportedOperationException(); }
        @Override public List<Consultation> findByPatientId(Long patientId) { throw new UnsupportedOperationException(); }
        @Override public List<Consultation> findByStatut(StatutConsultation statut) { throw new UnsupportedOperationException(); }
    }

    private static final class FakeActeRepository implements ActeRepository {
        private final Map<Long, Acte> contenu = new LinkedHashMap<>();

        void put(Acte acte) {
            contenu.put(acte.getId(), acte);
        }

        @Override public List<Acte> findAll() { return new ArrayList<>(contenu.values()); }
        @Override public List<Acte> findActifs() {
            return contenu.values().stream().filter(Acte::isActif).toList();
        }
        @Override public Optional<Acte> findById(Long id) { return Optional.ofNullable(contenu.get(id)); }
        @Override public Optional<Acte> findByCode(String code) {
            return contenu.values().stream().filter(a -> a.getCode().equals(code)).findFirst();
        }
        @Override public Acte save(Acte entity) { throw new UnsupportedOperationException(); }
        @Override public boolean update(Acte entity) { throw new UnsupportedOperationException(); }
        @Override public boolean deleteById(Long id) { throw new UnsupportedOperationException(); }
    }

    private static final class FakeActeRealiseRepository implements ActeRealiseRepository {
        private final Map<Long, ActeRealise> contenu = new LinkedHashMap<>();
        private final AtomicLong compteur = new AtomicLong();

        @Override public List<ActeRealise> findAll() { return new ArrayList<>(contenu.values()); }
        @Override public Optional<ActeRealise> findById(Long id) { return Optional.ofNullable(contenu.get(id)); }
        @Override public ActeRealise save(ActeRealise entity) {
            entity.setId(compteur.incrementAndGet());
            contenu.put(entity.getId(), entity);
            return entity;
        }
        @Override public boolean update(ActeRealise entity) {
            if (entity.getId() == null || !contenu.containsKey(entity.getId())) return false;
            contenu.put(entity.getId(), entity);
            return true;
        }
        @Override public boolean deleteById(Long id) { return contenu.remove(id) != null; }
        @Override public List<ActeRealise> findByConsultationId(Long consultationId) {
            return contenu.values().stream()
                    .filter(a -> consultationId.equals(a.getConsultationId()))
                    .toList();
        }
    }
}
