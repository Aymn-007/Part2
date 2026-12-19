package ma.alvelys.repository.jdbc.mySql;

import java.sql.Connection;
import java.util.List;
import ma.alvelys.domain.Certificat;
import ma.alvelys.repository.api.CertificatRepository;
import ma.alvelys.repository.jdbc.Part2CrudRepo;
import ma.alvelys.repository.jdbc.Part2Mappers;

/** Repository JDBC des certificats médicaux (Partie 2). */
public class MySqlCertificatRepository extends Part2CrudRepo<Certificat> implements CertificatRepository {

    private static final String SELECT_BASE = """
            SELECT cert.id, cert.consultation_id, cert.date_debut, cert.date_fin,
                   cert.motif, cert.date_emission,
                   CONCAT(p.prenom, ' ', p.nom) AS patient_nom,
                   CONCAT(u.prenom, ' ', u.nom) AS dentiste_nom,
                   c.date_consultation
              FROM certificat cert
              JOIN consultation c ON c.id = cert.consultation_id
              JOIN patient p      ON p.id = c.patient_id
              JOIN utilisateur u  ON u.id = c.dentiste_id
            """;

    private static final String ORDER_BY = " ORDER BY cert.date_debut DESC, cert.id DESC";
    private static final String INSERT = """
            INSERT INTO certificat (consultation_id, date_debut, date_fin, motif, date_emission)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE certificat
               SET consultation_id = ?, date_debut = ?, date_fin = ?, motif = ?, date_emission = ?
             WHERE id = ?
            """;
    private static final String DELETE = "DELETE FROM certificat WHERE id = ?";

    public MySqlCertificatRepository(Connection connection) {
        super(connection, "certificat", SELECT_BASE, ORDER_BY, "cert.id",
                Part2Mappers::toCertificat, Certificat::setId,
                INSERT, c -> new Object[]{c.getConsultationId(), c.getDateDebut(), c.getDateFin(),
                        c.getMotif(), c.getDateEmission()},
                UPDATE, c -> new Object[]{c.getConsultationId(), c.getDateDebut(), c.getDateFin(),
                        c.getMotif(), c.getDateEmission(), c.getId()},
                DELETE);
    }

    @Override
    public List<Certificat> findByConsultationId(Long consultationId) {
        if (consultationId == null) return List.of();
        return lire(SELECT_BASE + " WHERE cert.consultation_id = ?" + ORDER_BY, consultationId);
    }
}
