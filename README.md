# ALVELYS — Partie 2 (autonome)

Module autonome **Soins cliniques & Documents médicaux** : consultations, actes
réalisés, antécédents, ordonnances, certificats et export PDF.

Le code Java est aligné sur celui du projet principal `DentalProject` (mêmes packages
`ma.alvelys`, mêmes contrats publics). Ce dépôt ajoute uniquement un bootstrap JavaFX et
une configuration externe : il n'embarque ni identifiants MySQL, ni comptes de démonstration.

## Contenu

```
Part2/
  pom.xml                         Java 21, JavaFX 21, PDFBox 3.0.3, JUnit 5 (test)
  db/schema_part2.sql             schéma Partie 2 compatible avec alvelys_db
  db/part2_demo.sql               données fictives de démonstration (schéma intégré)
  docs/                           PART2.md, INTEGRATION_M2_PARTIE2.md
  screens/                        5 captures d'écran des interfaces
  src/main/java/ma/alvelys/
    Launcher.java                 point d'entrée JavaFX (5 onglets)
    config/ApplicationContext.java  IoC minimal + connexion JDBC
    domain/                       12 entités du domaine
    repository/api/               9 interfaces + CrudRepo
    repository/jdbc/              JdbcUtil, RowMapper, Part2Jdbc, Part2Mappers, Part2CrudRepo
    repository/jdbc/mySql/        9 repositories MySQL
    service/api/                  8 interfaces de service
    service/impl/                 9 implémentations + DocumentPdfService
    service/security/authorization/Permission.java
    shared/exception/             BusinessException, ValidationException, DataAccessException
    ui/controller/                5 contrôleurs FXML
    ui/view/Session.java          accès aux services cliniques
  src/main/resources/
    application.properties        configuration sans secret
    views/                       5 écrans FXML
    css/part2.css                 feuille de style partagée
  src/test/java/ma/alvelys/
    service/impl/                 ActeRealiseServiceImplTest, ConsultationServiceImplTest
    part2/Part2RefonteTest        cycle ordonnance, certificat + PDF, JDBC lecture seule
  screens/                        01-consultations ... 05-certificats (PNG 1240x760)
```

## Base de données

Le schéma est fourni dans `db/schema_part2.sql`. Il reprend les tables utilisées par la
Partie 2 du projet principal (`consultation`, `acte`, `acte_realise`, `antecedent`,
`dossier_medical`, `dossier_antecedent`, `medicament`, `ordonnance`, `ligne_ordonnance`,
`certificat`) et suppose les tables `patient` et `utilisateur` présentes.

```powershell
mysql -u root -p alvelys_db < db/schema_part2.sql
```

## Configuration (aucun secret versionné)

`src/main/resources/application.properties` ne contient que l'URL et le driver. Trois
façons de fournir les identifiants, sans jamais les committer :

1. variable d'environnement `ALVELYS_DB_PASSWORD` (recommandée) ;
2. propriété système `-Dalvelys.db.password=...` ;
3. copie locale `application.local.properties` (ignorée par Git) avec `dataSource.user`
   et `dataSource.pass`.

Un fichier externe peut aussi être indiqué avec `-Dalvelys.config=/chemin/config.properties`.

## Lancement

```powershell
mvn javafx:run
mvn clean package
java -jar target/alvelys-part2-1.0.0.jar
```

La fenêtre principale présente cinq onglets : Consultations, Actes réalisés, Antécédents,
Ordonnances et Certificats. Les ordonnances et certificats disposent des boutons
**Générer PDF**, **Ouvrir** et **Imprimer** ; les fichiers sont écrits dans
`~/Documents/ALVELYS/Documents medicaux`.

## Tests

```powershell
mvn test
```

Les trois classes de test couvrent les services cliniques (consultations, actes réalisés),
le cycle de vie d'une ordonnance, la validation des certificats et la génération PDF.
Le contrôle JDBC en lecture seule est ignoré s'il n'y a pas de configuration externe
(`-Dalvelys.config=...`) ou si MySQL n'est pas joignable.

## Captures d'écran

Le dossier `screens/` contient les captures des cinq interfaces (Consultations, Actes
réalisés, Antécédents, Ordonnances, Certificats), générées depuis l'application lancée
sur la base `alvelys_db`.

## Architecture

```
FXML / contrôleurs  ->  Session.clinique(Service, Permission)  ->  ServiceImpl
       ->  Repository (interface)  ->  MySqlXxxRepository  ->  Part2Jdbc / Part2Mappers  ->  MySQL
```

- aucun SQL dans les contrôleurs, aucun JavaFX dans les services ou repositories ;
- `Part2Jdbc` centralise préparation des `PreparedStatement`, clés générées et exceptions ;
- `Part2Mappers` regroupe la conversion `ResultSet` → entités sans toucher `RowMappers` ;
- règle métier conservée : une consultation liée à un rendez-vous ne peut être ni
  supprimée, ni voir son patient / dentiste modifiés, ni être réouverte.
