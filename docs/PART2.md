# Partie 2 — Soins cliniques

Contribution intégrée au projet **ALVÉLYS** (Java 27 · Maven · JavaFX FXML · JDBC · MySQL 8).

## 1. Périmètre livré

Deux modules fonctionnels de la Partie 2 sont terminés :

### a) Consultations

- création, consultation, modification et suppression d'une consultation ;
- clôture d'une consultation (`BROUILLON` → `CLOTUREE`) ;
- filtrage par patient et par statut ;
- écran JavaFX complet (tableau + formulaire + boutons) relié à MySQL.

### b) Actes réalisés

- catalogue des actes (`acte`) : code, libellé, prix de référence, actif ;
- ajout / modification / suppression d'un acte réalisé pendant une consultation ;
- prix de référence repris automatiquement si aucun prix n'est saisi ;
- calcul du **total de la consultation** (prix × quantité) ;
- filtrage des actes réalisés par consultation ;
- écran JavaFX dédié (tableau + formulaire + liste déroulante des actes).

> Modules restant à faire : antécédents médicaux, ordonnances / médicaments, certificats.

## 2. Architecture

La contribution respecte la chaîne du projet :
**Vue → Contrôleur → Service → Repository → JDBC → MySQL**.

| Couche | Fichier |
|---|---|
| Domaine | `domain/Consultation.java`, `domain/StatutConsultation.java` |
| Domaine | `domain/Acte.java`, `domain/ActeRealise.java` |
| Repositories (interfaces) | `repository/api/ConsultationRepository.java`, `ActeRepository.java`, `ActeRealiseRepository.java` |
| Repositories MySQL | `repository/jdbc/mySql/MySqlConsultationRepository.java`, `MySqlActeRepository.java`, `MySqlActeRealiseRepository.java` |
| Mappers JDBC | `repository/jdbc/RowMappers.java` (`toConsultation`, `toActe`, `toActeRealise`) |
| Services (interfaces) | `service/api/ConsultationService.java`, `ActeService.java`, `ActeRealiseService.java` |
| Services (implémentations) | `service/impl/ConsultationServiceImpl.java`, `ActeServiceImpl.java`, `ActeRealiseServiceImpl.java` |
| Contrôleurs JavaFX | `ui/controller/ConsultationController.java`, `ActesRealisesController.java` |
| Vues FXML | `resources/views/consultations.fxml`, `actes_realises.fxml` |
| Accueil | `HomeController.java` + `views/home.fxml` |
| Configuration IoC | `resources/application.properties` |
| Tests unitaires | `service/impl/ConsultationServiceImplTest.java`, `ActeRealiseServiceImplTest.java` |

### Injection IoC

```properties
dao.consultation     = ma.alvelys.repository.jdbc.mySql.MySqlConsultationRepository
dao.acte             = ma.alvelys.repository.jdbc.mySql.MySqlActeRepository
dao.acteRealise      = ma.alvelys.repository.jdbc.mySql.MySqlActeRealiseRepository
service.consultation = ma.alvelys.service.impl.ConsultationServiceImpl
service.acte         = ma.alvelys.service.impl.ActeServiceImpl
service.acteRealise  = ma.alvelys.service.impl.ActeRealiseServiceImpl
```

`ApplicationContext` crée les repositories (dépendance : `Connection`), puis les services
(dépendances : repositories) et les expose par leurs interfaces.

## 3. Base de données

| Table | Rôle |
|---|---|
| `consultation` | rendez-vous clinique d'un patient avec un dentiste |
| `acte` | catalogue des actes et prix de référence |
| `acte_realise` | acte effectué pendant une consultation, avec prix figé |

- Toutes les requêtes utilisent des `PreparedStatement` paramétrés (`?`) : pas d'injection SQL.
- Les lectures joignent `patient` et `utilisateur` pour afficher les noms.
- La connexion est partagée via `JdbcConnectionFactory` ; les repositories ne la ferment jamais.

## 4. Écrans JavaFX

Depuis l'accueil :

- **« Partie 2 — Ouvrir les consultations »**
- **« Partie 2 — Ouvrir les actes réalisés »**

| Écran | Actions |
|---|---|
| Consultations | Nouveau, Enregistrer, Clôturer, Supprimer, Actualiser |
| Actes réalisés | Nouveau, Enregistrer, Supprimer, Actualiser, Filtrer par consultation |

Règles métier appliquées par les services :

- identifiants et quantités positifs, date et statut obligatoires ;
- consultation et acte doivent exister ;
- impossible d'ajouter/modifier un acte sur une consultation **clôturée** ;
- impossible d'utiliser un acte **inactif** ;
- prix de référence repris si le prix appliqué est vide.

## 5. Vérifications effectuées

| Vérification | Résultat |
|---|---|
| Compilation Maven avec JDK 27 | `BUILD SUCCESS` |
| Tests unitaires (consultations + actes réalisés + IoC) | **15 tests, 0 échec** |
| Chargement des 3 vues FXML (`home`, `consultations`, `actes_realises`) | OK |
| Lecture MySQL avec jointures | 2 consultations, 1 acte réalisé |
| `INSERT` / `UPDATE` / `DELETE` via les repositories | OK |
| Chaîne IoC → service → repository (ajout + total + suppression) | OK |
| Filtres par patient, statut et consultation | OK |

## 6. Avancement de la Partie 2

Métrique retenue : **modules fonctionnels terminés / 5 modules**.

| Module | État | Avancement |
|---|---|---|
| Consultations | Terminé | 100 % |
| Actes réalisés | Terminé | 100 % |
| Antécédents médicaux | À faire | 0 % |
| Ordonnances / médicaments | À faire | 0 % |
| Certificats | À faire | 0 % |
| **Partie 2 (2 modules / 5)** | **En cours** | **40 %** |

Détail complémentaire :

| Indicateur | Réalisé | Total | Pourcentage |
|---|---|---|---|
| Modules fonctionnels | 2 | 5 | **40 %** |
| Tables couvertes | 3 (`consultation`, `acte`, `acte_realise`) | 9 | **33 %** |
| Couches des 2 modules livrés | 100 % | 100 % | **100 %** |

Prochaine étape pour monter à 60 % : ajouter le module **Antécédents médicaux**
(`antecedent`, `dossier_antecedent`) sur le même modèle.

## 7. Lancer

```bash
# Base : exécuter src/main/resources/db/schema.sql (MySQL Workbench)
mvn clean package
mvn javafx:run
# ou : java -jar target/alvelys-1.0-SNAPSHOT.jar
```

La configuration JDBC se trouve dans `src/main/resources/application.properties`
(`dataSource.url`, `dataSource.user`, `dataSource.pass`).
