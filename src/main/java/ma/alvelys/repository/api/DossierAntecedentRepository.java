package ma.alvelys.repository.api;

import java.util.List;
import java.util.Optional;
import ma.alvelys.domain.DossierAntecedent;

/**
 * Contrat d'accès aux antécédents rattachés aux dossiers médicaux.
 *
 * <p>La clé métier est le couple {@code (dossierId, antecedentId)} : les opérations
 * d'écriture utilisent donc ces deux identifiants plutôt qu'un identifiant unique.</p>
 */
public interface DossierAntecedentRepository {

    List<DossierAntecedent> findAll();

    List<DossierAntecedent> findByDossierId(Long dossierId);

    List<DossierAntecedent> findByPatientId(Long patientId);

    Optional<DossierAntecedent> findByIds(Long dossierId, Long antecedentId);

    /** Identifiant du dossier médical d'un patient, ou vide si le dossier n'existe pas. */
    Optional<Long> findDossierIdByPatientId(Long patientId);

    /** Insère le lien si absent, sinon met à jour le niveau de risque et le commentaire. */
    DossierAntecedent save(DossierAntecedent dossierAntecedent);

    boolean update(DossierAntecedent dossierAntecedent);

    boolean deleteByIds(Long dossierId, Long antecedentId);

    int deleteByDossierId(Long dossierId);
}
