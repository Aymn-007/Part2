package ma.alvelys.part2;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.domain.Antecedent;
import ma.alvelys.domain.Certificat;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.DossierAntecedent;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Medicament;
import ma.alvelys.domain.NiveauRisque;
import ma.alvelys.domain.Ordonnance;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.domain.StatutOrdonnance;
import ma.alvelys.repository.api.CertificatRepository;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.repository.api.CrudRepo;
import ma.alvelys.repository.api.LigneOrdonnanceRepository;
import ma.alvelys.repository.api.MedicamentRepository;
import ma.alvelys.repository.api.OrdonnanceRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlActeRealiseRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlActeRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlAntecedentRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlCertificatRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlConsultationRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlDossierAntecedentRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlLigneOrdonnanceRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlMedicamentRepository;
import ma.alvelys.repository.jdbc.mySql.MySqlOrdonnanceRepository;
import ma.alvelys.service.impl.CertificatServiceImpl;
import ma.alvelys.service.impl.DocumentPdfService;
import ma.alvelys.service.impl.OrdonnanceServiceImpl;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;
import org.junit.jupiter.api.Test;

/**
 * Tests de non-régression de la refonte Partie 2.
 *
 * <p>Cette classe vit sur la branche {@code test/part2-refonte} : elle n'est pas versée
 * dans {@code main}. Les trois premiers tests tournent sans base (faux repositories en
 * mémoire) ; le dernier est un contrôle read-only exécuté uniquement si une config JDBC
 * externe est fournie via {@code -Dalvelys.config=...} (aucun secret dans le code).</p>
 */
class Part2RefonteTest {

    @Test
    void cycleDeVieCompletDuneOrdonnance() {
        var consultations = new ConsultationMemoire();
        var consultation = consultation(10L);
        consultations.donnees.put(10L, consultation);

        var medicaments = new MedicamentMemoire();
        var medicament = new Medicament("Amoxicilline", "Gélule", "500 mg", true);
        medicament.setId(20L);
        medicaments.donnees.put(20L, medicament);

        var service = new OrdonnanceServiceImpl(
                new OrdonnanceMemoire(), new LigneMemoire(), consultations, medicaments);

        var ordonnance = service.creer(new Ordonnance(10L, 2L, null, null, "Conseils post-soins"));
        assertEquals(StatutOrdonnance.BROUILLON, ordonnance.getStatut());
        assertTrue(ordonnance.isBrouillon());

        var sansLigne = assertThrows(BusinessException.class, () -> service.emettre(ordonnance.getId()));
        assertTrue(sansLigne.getMessage().contains("médicament"));

        var ligne = service.ajouterLigne(new LigneOrdonnance(
                ordonnance.getId(), 20L, "1 gélule", "3 fois par jour", "7 jours", "Après les repas"));
        assertNotNull(ligne.getId());
        assertEquals(1, service.listerLignes(ordonnance.getId()).size());

        var emise = service.emettre(ordonnance.getId());
        assertEquals(StatutOrdonnance.EMISE, emise.getStatut());
        assertFalse(emise.isBrouillon());
        assertThrows(BusinessException.class, () -> service.modifier(emise));
        assertThrows(BusinessException.class, () -> service.supprimer(ordonnance.getId()));
    }

    @Test
    void certificatValideLesDatesEtGenereUnPdf() throws Exception {
        var consultations = new ConsultationMemoire();
        consultations.donnees.put(10L, consultation(10L));
        var service = new CertificatServiceImpl(new CertificatMemoire(), consultations);

        var debut = LocalDate.now().minusDays(2);
        var fin = LocalDate.now().plusDays(5);
        var certificat = service.creer(new Certificat(10L, debut, fin, "Arrêt de travail", LocalDate.now()));
        assertTrue(certificat.getDureeJours() > 0);

        var erreur = assertThrows(ValidationException.class, () -> service.creer(
                new Certificat(10L, fin, debut, "Dates inversées", LocalDate.now())));
        assertTrue(erreur.getFieldErrors().containsKey("dateFin"));

        var pdf = new DocumentPdfService();
        var chemin = pdf.genererCertificat(certificat);
        try {
            assertTrue(Files.size(chemin) > 0);
            var octets = Files.readAllBytes(chemin);
            assertEquals("%PDF-", new String(octets, 0, 5, StandardCharsets.ISO_8859_1));
        } finally {
            Files.deleteIfExists(chemin);
        }
    }

    @Test
    void helpersDuDomaineRestentStables() {
        var acte = new ActeRealise(10L, 20L, "11", 2, new BigDecimal("12.50"));
        assertEquals(0, new BigDecimal("25.00").compareTo(acte.getMontant()));

        var consultation = consultation(10L);
        assertFalse(consultation.isCloturee());
        consultation.setStatut(StatutConsultation.CLOTUREE);
        assertTrue(consultation.isCloturee());

        var ordonnance = new Ordonnance(10L, 2L, LocalDateTime.now(),
                StatutOrdonnance.BROUILLON, null);
        assertTrue(ordonnance.isBrouillon());
        ordonnance.setStatut(StatutOrdonnance.EMISE);
        assertFalse(ordonnance.isBrouillon());

        var premier = new DossierAntecedent(1L, 2L, NiveauRisque.FAIBLE, "a");
        var second = new DossierAntecedent(1L, 2L, NiveauRisque.ELEVE, "b");
        assertTrue(premier.sameKey(second));
    }

    @Test
    void repositoriesMysqlRepondentEnLectureSeule() throws Exception {
        var config = System.getProperty("alvelys.config");
        assumeTrue(config != null, "Pas de config externe : contrôle d'intégration ignoré");

        var props = new Properties();
        try (var reader = Files.newBufferedReader(Path.of(config), StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        Class.forName(props.getProperty("dataSource.driver", "com.mysql.cj.jdbc.Driver"));
        try (var connexion = DriverManager.getConnection(
                props.getProperty("dataSource.url"),
                props.getProperty("dataSource.user"),
                props.getProperty("dataSource.pass"))) {

            assertAll(
                    () -> assertNotNull(new MySqlConsultationRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlActeRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlActeRealiseRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlAntecedentRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlCertificatRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlDossierAntecedentRepository(connexion).findAll()),
                    () -> assertEquals(0, new MySqlLigneOrdonnanceRepository(connexion).findByOrdonnanceId(-1L).size()),
                    () -> assertEquals(0, new MySqlLigneOrdonnanceRepository(connexion).countByOrdonnanceId(-1L)),
                    () -> assertNotNull(new MySqlMedicamentRepository(connexion).findAll()),
                    () -> assertNotNull(new MySqlOrdonnanceRepository(connexion).findAll())
            );
        }
    }

    // ------------------------------------------------------------------ utilitaires

    private static Consultation consultation(long id) {
        var c = new Consultation(1L, 2L, LocalDateTime.now(), StatutConsultation.BROUILLON);
        c.setId(id);
        return c;
    }

    private abstract static class Memoire<T> implements CrudRepo<T, Long> {
        final Map<Long, T> donnees = new LinkedHashMap<>();
        private final AtomicLong sequence = new AtomicLong(1000);

        abstract Long id(T entite);
        abstract T avecId(T entite, long id);

        @Override public List<T> findAll() { return new ArrayList<>(donnees.values()); }
        @Override public Optional<T> findById(Long id) { return Optional.ofNullable(donnees.get(id)); }
        @Override public T save(T entite) {
            long id = sequence.incrementAndGet();
            var enregistre = avecId(entite, id);
            donnees.put(id, enregistre);
            return enregistre;
        }
        @Override public boolean update(T entite) {
            if (!donnees.containsKey(id(entite))) return false;
            donnees.put(id(entite), entite);
            return true;
        }
        @Override public boolean deleteById(Long id) { return donnees.remove(id) != null; }
    }

    private static final class ConsultationMemoire extends Memoire<Consultation> implements ConsultationRepository {
        @Override Long id(Consultation e) { return e.getId(); }
        @Override Consultation avecId(Consultation e, long id) { e.setId(id); return e; }
        @Override public List<Consultation> findByPatientId(Long patientId) {
            return donnees.values().stream().filter(c -> c.getPatientId().equals(patientId)).toList();
        }
        @Override public List<Consultation> findByStatut(StatutConsultation statut) {
            return donnees.values().stream().filter(c -> c.getStatut() == statut).toList();
        }
    }

    private static final class OrdonnanceMemoire extends Memoire<Ordonnance> implements OrdonnanceRepository {
        @Override Long id(Ordonnance e) { return e.getId(); }
        @Override Ordonnance avecId(Ordonnance e, long id) { e.setId(id); return e; }
        @Override public List<Ordonnance> findByConsultationId(Long consultationId) {
            return donnees.values().stream().filter(o -> o.getConsultationId().equals(consultationId)).toList();
        }
        @Override public List<Ordonnance> findByStatut(StatutOrdonnance statut) {
            return donnees.values().stream().filter(o -> o.getStatut() == statut).toList();
        }
    }

    private static final class CertificatMemoire extends Memoire<Certificat> implements CertificatRepository {
        @Override Long id(Certificat e) { return e.getId(); }
        @Override Certificat avecId(Certificat e, long id) { e.setId(id); return e; }
        @Override public List<Certificat> findByConsultationId(Long consultationId) {
            return donnees.values().stream().filter(c -> c.getConsultationId().equals(consultationId)).toList();
        }
    }

    private static final class MedicamentMemoire extends Memoire<Medicament> implements MedicamentRepository {
        @Override Long id(Medicament e) { return e.getId(); }
        @Override Medicament avecId(Medicament e, long id) { e.setId(id); return e; }
        @Override public List<Medicament> findActifs() {
            return donnees.values().stream().filter(Medicament::isActif).toList();
        }
        @Override public List<Medicament> search(String texte) {
            return donnees.values().stream()
                    .filter(m -> m.getNom().toLowerCase().contains(texte.toLowerCase())).toList();
        }
    }

    private static final class LigneMemoire implements LigneOrdonnanceRepository {
        private final Map<Long, LigneOrdonnance> donnees = new LinkedHashMap<>();
        private final AtomicLong sequence = new AtomicLong(2000);

        @Override public List<LigneOrdonnance> findByOrdonnanceId(Long ordonnanceId) {
            return donnees.values().stream()
                    .filter(l -> l.getOrdonnanceId().equals(ordonnanceId)).toList();
        }
        @Override public Optional<LigneOrdonnance> findById(Long id) {
            return Optional.ofNullable(donnees.get(id));
        }
        @Override public LigneOrdonnance save(LigneOrdonnance ligne) {
            ligne.setId(sequence.incrementAndGet());
            donnees.put(ligne.getId(), ligne);
            return ligne;
        }
        @Override public boolean update(LigneOrdonnance ligne) {
            return donnees.putIfAbsent(ligne.getId(), ligne) != null;
        }
        @Override public boolean deleteById(Long id) { return donnees.remove(id) != null; }
        @Override public int deleteByOrdonnanceId(Long ordonnanceId) {
            int avant = donnees.size();
            donnees.values().removeIf(l -> l.getOrdonnanceId().equals(ordonnanceId));
            return avant - donnees.size();
        }
        @Override public int countByOrdonnanceId(Long ordonnanceId) {
            return (int) donnees.values().stream().filter(l -> l.getOrdonnanceId().equals(ordonnanceId)).count();
        }
    }
}
