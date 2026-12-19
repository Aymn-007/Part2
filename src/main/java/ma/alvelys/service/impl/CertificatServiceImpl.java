package ma.alvelys.service.impl;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ma.alvelys.domain.Certificat;
import ma.alvelys.repository.api.CertificatRepository;
import ma.alvelys.repository.api.ConsultationRepository;
import ma.alvelys.service.api.CertificatService;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Règles métier des certificats médicaux :
 * <ul>
 *   <li>la consultation doit exister ;</li>
 *   <li>les dates de début et de fin sont obligatoires et cohérentes ;</li>
 *   <li>la date d'émission vaut le jour courant si elle n'est pas fournie.</li>
 * </ul>
 */
public class CertificatServiceImpl implements CertificatService {

    private final CertificatRepository repository;
    private final ConsultationRepository consultationRepository;

    public CertificatServiceImpl(CertificatRepository repository,
                                 ConsultationRepository consultationRepository) {
        if (repository == null || consultationRepository == null) {
            throw new IllegalArgumentException("Les repositories sont obligatoires");
        }
        this.repository = repository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    public List<Certificat> lister() {
        return repository.findAll();
    }

    @Override
    public List<Certificat> listerParConsultation(Long consultationId) {
        return repository.findByConsultationId(consultationId);
    }

    @Override
    public Optional<Certificat> trouver(Long id) {
        if (id == null) return Optional.empty();
        return repository.findById(id);
    }

    @Override
    public Certificat creer(Certificat certificat) {
        if (certificat == null) {
            throw new ValidationException(Map.of("certificat", "Le certificat est obligatoire"));
        }
        certificat.setId(null);
        valider(certificat);
        if (certificat.getDateEmission() == null) {
            certificat.setDateEmission(LocalDate.now());
        }
        return repository.save(certificat);
    }

    @Override
    public Certificat modifier(Certificat certificat) {
        if (certificat == null || certificat.getId() == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez le certificat à modifier"));
        }
        valider(certificat);
        if (certificat.getDateEmission() == null) {
            certificat.setDateEmission(LocalDate.now());
        }
        if (!repository.update(certificat)) {
            throw new BusinessException("Certificat introuvable : n°" + certificat.getId());
        }
        return repository.findById(certificat.getId()).orElse(certificat);
    }

    @Override
    public void supprimer(Long id) {
        if (id == null) {
            throw new ValidationException(Map.of("id", "Sélectionnez un certificat à supprimer"));
        }
        if (!repository.deleteById(id)) {
            throw new BusinessException("Certificat introuvable : n°" + id);
        }
    }

    private void valider(Certificat certificat) {
        var errors = new LinkedHashMap<String, String>();

        if (certificat.getConsultationId() == null || certificat.getConsultationId() <= 0) {
            errors.put("consultationId", "L'identifiant de la consultation doit être un nombre positif");
        }
        if (certificat.getDateDebut() == null) {
            errors.put("dateDebut", "La date de début est obligatoire");
        }
        if (certificat.getDateFin() == null) {
            errors.put("dateFin", "La date de fin est obligatoire");
        }
        if (certificat.getDateDebut() != null && certificat.getDateFin() != null
                && certificat.getDateFin().isBefore(certificat.getDateDebut())) {
            errors.put("dateFin", "La date de fin doit être postérieure ou égale à la date de début");
        }
        var motif = certificat.getMotif() == null ? "" : certificat.getMotif().trim();
        if (motif.length() > 255) {
            errors.put("motif", "Le motif ne doit pas dépasser 255 caractères");
        }
        ValidationException.throwIfAny(errors);

        consultationRepository.findById(certificat.getConsultationId())
                .orElseThrow(() -> new BusinessException(
                        "Consultation introuvable : n°" + certificat.getConsultationId()));

        certificat.setMotif(motif.isEmpty() ? null : motif);
    }
}
