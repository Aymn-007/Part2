package ma.alvelys.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import ma.alvelys.repository.api.ActeRealiseRepository;
import ma.alvelys.repository.api.ActeRepository;
import ma.alvelys.repository.api.AntecedentRepository;
import ma.alvelys.repository.api.CertificatRepository;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.repository.api.DossierAntecedentRepository;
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
import ma.alvelys.service.api.ActeRealiseService;
import ma.alvelys.service.api.ActeService;
import ma.alvelys.service.api.AntecedentService;
import ma.alvelys.service.api.CertificatService;
import ma.alvelys.service.api.ConsultationService;
import ma.alvelys.service.api.DossierAntecedentService;
import ma.alvelys.service.api.MedicamentService;
import ma.alvelys.service.api.OrdonnanceService;
import ma.alvelys.service.impl.ActeRealiseServiceImpl;
import ma.alvelys.service.impl.ActeServiceImpl;
import ma.alvelys.service.impl.AntecedentServiceImpl;
import ma.alvelys.service.impl.CertificatServiceImpl;
import ma.alvelys.service.impl.ConsultationServiceImpl;
import ma.alvelys.service.impl.DocumentPdfService;
import ma.alvelys.service.impl.DossierAntecedentServiceImpl;
import ma.alvelys.service.impl.MedicamentServiceImpl;
import ma.alvelys.service.impl.OrdonnanceServiceImpl;

/**
 * Conteneur IoC minimal du dépôt autonome Partie 2 (singleton).
 *
 * <p>Il lit la configuration JDBC, ouvre la connexion puis assemble explicitement les
 * repositories et les services. Aucun mot de passe n'est embarqué : la valeur peut venir
 * d'un fichier local ignoré par Git, de la propriété système {@code alvelys.db.password}
 * ou de la variable d'environnement {@code ALVELYS_DB_PASSWORD}.</p>
 */
public final class ApplicationContext {

    public static final String CONFIG_PROPERTY = "alvelys.config";
    private static final String LOCAL_CONFIG = "application.local.properties";
    private static final String CLASSPATH_CONFIG = "/application.properties";

    private static final ApplicationContext INSTANCE = new ApplicationContext();

    private final Map<Class<?>, Object> beans = new HashMap<>();
    private Properties properties = new Properties();
    private String initializationError;

    private ApplicationContext() {
        try {
            properties = chargerConfiguration();
            String password = motDePasse();

            Class.forName(properties.getProperty("dataSource.driver", "com.mysql.cj.jdbc.Driver"));
            var connection = DriverManager.getConnection(
                    properties.getProperty("dataSource.url"),
                    properties.getProperty("dataSource.user", "root"),
                    password);
            beans.put(Connection.class, connection);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> fermer(connection)));

            assembler(connection);
        } catch (Exception e) {
            initializationError = e.getClass().getSimpleName() + " : " + e.getMessage();
            System.err.println("[IoC] Démarrage en échec : " + initializationError);
        }
    }

    public static ApplicationContext getInstance() {
        return INSTANCE;
    }

    /** Retourne le composant enregistré pour ce type (interface de préférence). */
    public <T> T getBean(Class<T> type) {
        var bean = beans.get(type);
        if (bean == null) {
            throw new IllegalStateException("Aucun composant de type " + type.getSimpleName()
                    + (initializationError == null ? "" : " (démarrage en échec : " + initializationError + ")"));
        }
        return type.cast(bean);
    }

    public boolean isReady() {
        return initializationError == null;
    }

    public String getInitializationError() {
        return initializationError;
    }

    public String getProperty(String key, String fallback) {
        return properties.getProperty(key, fallback);
    }

    // ------------------------------------------------------------------ configuration

    private static Properties chargerConfiguration() throws IOException {
        var result = new Properties();
        var externe = System.getProperty(CONFIG_PROPERTY);
        if (externe != null && !externe.isBlank()) {
            try (var reader = Files.newBufferedReader(Path.of(externe))) {
                result.load(reader);
            }
            return result;
        }
        var local = Path.of(LOCAL_CONFIG);
        if (Files.isRegularFile(local)) {
            try (var reader = Files.newBufferedReader(local)) {
                result.load(reader);
            }
            return result;
        }
        try (InputStream in = ApplicationContext.class.getResourceAsStream(CLASSPATH_CONFIG)) {
            if (in == null) {
                throw new IOException("Configuration introuvable : " + CLASSPATH_CONFIG);
            }
            result.load(in);
        }
        return result;
    }

    private String motDePasse() {
        var systeme = System.getProperty("alvelys.db.password");
        if (systeme != null && !systeme.isBlank()) return systeme;
        var environnement = System.getenv("ALVELYS_DB_PASSWORD");
        if (environnement != null && !environnement.isBlank()) return environnement;
        return properties.getProperty("dataSource.pass", "");
    }

    private static void fermer(Connection connection) {
        try {
            connection.close();
        } catch (Exception e) {
            System.err.println("[IoC] Fermeture JDBC : " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ assemblage

    private void assembler(Connection c) {
        ActeRepository acteRepo = new MySqlActeRepository(c);
        ActeRealiseRepository acteRealiseRepo = new MySqlActeRealiseRepository(c);
        AntecedentRepository antecedentRepo = new MySqlAntecedentRepository(c);
        CertificatRepository certificatRepo = new MySqlCertificatRepository(c);
        ConsultationRepository consultationRepo = new MySqlConsultationRepository(c);
        DossierAntecedentRepository dossierRepo = new MySqlDossierAntecedentRepository(c);
        LigneOrdonnanceRepository ligneRepo = new MySqlLigneOrdonnanceRepository(c);
        MedicamentRepository medicamentRepo = new MySqlMedicamentRepository(c);
        OrdonnanceRepository ordonnanceRepo = new MySqlOrdonnanceRepository(c);

        beans.put(ActeRepository.class, acteRepo);
        beans.put(ActeRealiseRepository.class, acteRealiseRepo);
        beans.put(AntecedentRepository.class, antecedentRepo);
        beans.put(CertificatRepository.class, certificatRepo);
        beans.put(ConsultationRepository.class, consultationRepo);
        beans.put(DossierAntecedentRepository.class, dossierRepo);
        beans.put(LigneOrdonnanceRepository.class, ligneRepo);
        beans.put(MedicamentRepository.class, medicamentRepo);
        beans.put(OrdonnanceRepository.class, ordonnanceRepo);

        beans.put(ActeService.class, new ActeServiceImpl(acteRepo));
        beans.put(ActeRealiseService.class,
                new ActeRealiseServiceImpl(acteRealiseRepo, consultationRepo, acteRepo));
        beans.put(AntecedentService.class, new AntecedentServiceImpl(antecedentRepo));
        beans.put(CertificatService.class,
                new CertificatServiceImpl(certificatRepo, consultationRepo));
        beans.put(ConsultationService.class, new ConsultationServiceImpl(consultationRepo));
        beans.put(DossierAntecedentService.class,
                new DossierAntecedentServiceImpl(dossierRepo, antecedentRepo));
        beans.put(MedicamentService.class, new MedicamentServiceImpl(medicamentRepo));
        beans.put(OrdonnanceService.class,
                new OrdonnanceServiceImpl(ordonnanceRepo, ligneRepo, consultationRepo, medicamentRepo));
        beans.put(DocumentPdfService.class, new DocumentPdfService());

        System.out.println("[IoC] " + beans.size() + " composant(s) enregistré(s).");
    }
}
