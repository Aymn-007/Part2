-- ALVELYS — données fictives Partie 2 (schema_integration.sql).
-- Base de démonstration isolée uniquement. Aucun mot de passe n'est modifié.

INSERT INTO antecedent (libelle, categorie, actif) VALUES
('Allergie à la pénicilline', 'ALLERGIE', 1),
('Diabète type 2', 'MALADIE_CHRONIQUE', 1),
('Hypertension artérielle', 'MALADIE_CHRONIQUE', 1),
('Asthme', 'MALADIE_CHRONIQUE', 1),
('Extraction dent de sagesse', 'CHIRURGIE', 1);

INSERT INTO medicament (nom, forme, dosage_reference, actif) VALUES
('Amoxicilline', 'Gélule', '500 mg', 1),
('Paracétamol', 'Comprimé', '1 g', 1),
('Ibuprofène', 'Comprimé', '400 mg', 1),
('Chlorhexidine', 'Bain de bouche', '0,12 %', 1);

SET @dossier = (SELECT id FROM dossier_medical WHERE patient_id = 1 LIMIT 1);

INSERT INTO dossier_antecedent (dossier_id, antecedent_id, niveau_risque, commentaire) VALUES
(@dossier, (SELECT id FROM antecedent WHERE libelle = 'Allergie à la pénicilline'), 'ELEVE',
 'Éviter les bêta-lactamines'),
(@dossier, (SELECT id FROM antecedent WHERE libelle = 'Diabète type 2'), 'MOYEN',
 'Contrôle glycémique avant chirurgie');

INSERT INTO consultation (patient_id, dentiste_id, date_consultation, diagnostic, statut)
VALUES (1, 3, NOW(), 'Carie profonde sur la dent 36', 'BROUILLON');

SET @consult = LAST_INSERT_ID();

INSERT INTO ordonnance (consultation_id, dentiste_id, date_emission, statut, recommandations)
VALUES (@consult, 3, NOW(), 'BROUILLON', 'Prendre les médicaments après les repas.');

SET @ordo = (SELECT id FROM ordonnance WHERE consultation_id = @consult ORDER BY id LIMIT 1);

INSERT INTO ligne_ordonnance (ordonnance_id, medicament_id, posologie, frequence, duree, instructions) VALUES
(@ordo, (SELECT id FROM medicament WHERE nom = 'Amoxicilline'), '1 gélule', '3 fois par jour', '7 jours',
 'Après les repas'),
(@ordo, (SELECT id FROM medicament WHERE nom = 'Paracétamol'), '1 comprimé', '3 fois par jour', '5 jours',
 'En cas de douleur');

INSERT INTO certificat (consultation_id, date_debut, date_fin, motif, date_emission)
VALUES (@consult, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY),
        'Arrêt de travail après soins dentaires', CURDATE());
