# Intégration M2 / Partie 2 — 10 décembre 2026

Sources : main edc03ab4f267574d1e2129b359ec2b49d43b9c5f, feat/part2-clinical 001366adc3c40ddd0c01503cb55cf8ac77a4b1f5.

- Accueil partagé : agenda M2 et écrans cliniques, contrôles de permission conservés. Ordonnances et certificats restent des modules en cours (pas d'écran livré).
- ConsultationController : sélection depuis l'agenda conservée ; couleur du message Partie 2 intégrée.
- Configuration : ajout des déclarations IoC cliniques ; les configurations locales anciennes reçoivent les composants manquants du classpath, sans modifier les identifiants JDBC locaux.
- BDD : utiliser exclusivement src/main/resources/db/schema_integration.sql (26 tables). Les modifications incompatibles de schema.sql de la branche clinique ne sont pas reprises. Ne pas réimporter un schéma sur une base contenant des données.
- part2_demo.sql : uniquement sur une base fictive isolée, après seed_demo.sql. Le script ne réinitialise plus les mots de passe. Les identifiants indiqués dans le rapport historique ne sont pas garantis ; créer des comptes locaux BCrypt avec des mots de passe propres à chaque installation.
- Finance : services existants préservés ; pas de nouvelle interface financière dans cette intégration.

## Validation restante

Compilation Maven JDK 27 et tests sur MySQL local : lancement, agenda, ouverture/clôture consultation liée, antécédents, permissions des trois rôles, facturation existante. La branche d'intégration n'est pas une validation d'exécution. Ne pas fusionner dans main avant validation.
