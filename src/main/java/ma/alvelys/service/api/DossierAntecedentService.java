package ma.alvelys.service.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.DossierAntecedent;

/** Cas d'utilisation des antécédents rattachés au dossier médical d'un patient. */
public interface DossierAntecedentService {

    List<DossierAntecedent> listerParPatient(Long patientId);

    List<DossierAntecedent> listerParDossier(Long dossierId);

    Optional<DossierAntecedent> trouver(Long dossierId, Long antecedentId);

    /**
     * Rattache un antécédent au dossier médical du patient.
     * Le dossier est résolu automatiquement à partir de {@code patientId}.
     */
    DossierAntecedent affecterPourPatient(DossierAntecedent dossierAntecedent);

    DossierAntecedent modifier(DossierAntecedent dossierAntecedent);

    void retirer(Long dossierId, Long antecedentId);

    /** Identifiant du dossier médical du patient, ou vide s'il n'existe pas. */
    Optional<Long> dossierDuPatient(Long patientId);
}
