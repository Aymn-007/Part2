package ma.alvelys.service.impl;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import ma.alvelys.domain.Certificat;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Ordonnance;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Génération et ouverture/impression des documents médicaux de la Partie 2.
 *
 * <p>Deux documents sont produits :</p>
 * <ul>
 *   <li>{@link #genererOrdonnance(Ordonnance, List)} : l'en-tête et les lignes de prescription ;</li>
 *   <li>{@link #genererCertificat(Certificat)} : le certificat médical avec sa période de validité.</li>
 * </ul>
 *
 * <p>Les fichiers sont écrits dans {@code ~/Documents/ALVELYS/Documents medicaux} (dossier créé
 * automatiquement). Aucun identifiant ni mot de passe de connexion n'est inclus dans le PDF.</p>
 */
public class DocumentPdfService {

    /** Dossier de sortie des documents générés. */
    public static final Path DOSSIER = Path.of(System.getProperty("user.home"),
            "Documents", "ALVELYS", "Documents medicaux");

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final PDFont NORMAL = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDFont GRAS = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private static final float MARGE = 50f;
    private static final float LARGEUR_UTILE = PDRectangle.A4.getWidth() - 2 * MARGE;
    private static final float HAUTEUR_PAGE = PDRectangle.A4.getHeight();

    /** Génère l'ordonnance et retourne le chemin du fichier PDF créé. */
    public Path genererOrdonnance(Ordonnance ordonnance, List<LigneOrdonnance> lignes) throws IOException {
        if (ordonnance == null) {
            throw new IllegalArgumentException("L'ordonnance est obligatoire");
        }
        var prescriptions = lignes == null ? List.<LigneOrdonnance>of() : lignes;
        var cible = preparerDossier("ordonnance", id(ordonnance.getId()));

        try (var document = new PDDocument(); var ecrivain = new Ecrivain(document)) {
            ecrivain.titre("ALVELYS - Ordonnance n°" + id(ordonnance.getId()));
            ecrivain.ligne("Statut : " + libelleStatut(ordonnance), true);
            ecrivain.ligne("Date d'émission : " + formater(ordonnance.getDateEmission()), false);
            ecrivain.separateur();
            ecrivain.ligne("Patient : " + valeur(ordonnance.getPatientNom()), false);
            ecrivain.ligne("Dentiste : " + valeur(ordonnance.getDentisteNom()), false);
            ecrivain.ligne("Consultation du : " + formater(ordonnance.getDateConsultation()), false);
            ecrivain.espace();
            ecrivain.ligne("RECOMMANDATIONS", true);
            ecrivain.ligne(valeur(ordonnance.getRecommandations()), false);
            ecrivain.espace();
            ecrivain.ligne("PRESCRIPTION (" + prescriptions.size() + " ligne(s))", true);
            ecrivain.separateur();

            if (prescriptions.isEmpty()) {
                ecrivain.ligne("Aucune ligne de prescription.", false);
            } else {
                int rang = 1;
                for (var ligne : prescriptions) {
                    var medicament = new StringBuilder();
                    medicament.append(rang++).append(". ").append(valeur(ligne.getMedicamentNom()));
                    if (ligne.getMedicamentForme() != null && !ligne.getMedicamentForme().isBlank()) {
                        medicament.append(" (").append(ligne.getMedicamentForme());
                        if (ligne.getMedicamentDosage() != null && !ligne.getMedicamentDosage().isBlank()) {
                            medicament.append(", ").append(ligne.getMedicamentDosage());
                        }
                        medicament.append(')');
                    }
                    ecrivain.ligne(medicament.toString(), true);
                    ecrivain.ligne("   Posologie : " + valeur(ligne.getPosologie()), false);
                    ecrivain.ligne("   Fréquence : " + valeur(ligne.getFrequence())
                            + "   |   Durée : " + valeur(ligne.getDuree()), false);
                    if (ligne.getInstructions() != null && !ligne.getInstructions().isBlank()) {
                        ecrivain.ligne("   Instructions : " + ligne.getInstructions(), false);
                    }
                    ecrivain.espace(4);
                }
            }
            ecrivain.espace();
            ecrivain.ligne("Document établi par le cabinet dentaire ALVELYS.", false);
            ecrivain.terminer();
            document.save(cible.toFile());
        }
        return cible;
    }

    /** Génère le certificat médical et retourne le chemin du fichier PDF créé. */
    public Path genererCertificat(Certificat certificat) throws IOException {
        if (certificat == null) {
            throw new IllegalArgumentException("Le certificat est obligatoire");
        }
        var cible = preparerDossier("certificat", id(certificat.getId()));

        try (var document = new PDDocument(); var ecrivain = new Ecrivain(document)) {
            ecrivain.titre("ALVELYS - Certificat médical n°" + id(certificat.getId()));
            ecrivain.ligne("Date d'émission : " + formater(certificat.getDateEmission()), true);
            ecrivain.separateur();
            ecrivain.ligne("Patient : " + valeur(certificat.getPatientNom()), false);
            ecrivain.ligne("Dentiste : " + valeur(certificat.getDentisteNom()), false);
            ecrivain.ligne("Consultation du : " + formater(certificat.getDateConsultation()), false);
            ecrivain.espace();
            ecrivain.ligne("CERTIFIE QUE", true);
            ecrivain.ligne("Le patient susmentionné a fait l'objet de soins dentaires au cabinet ALVELYS.", false);
            ecrivain.ligne("Motif : " + valeur(certificat.getMotif()), false);
            ecrivain.espace();
            ecrivain.ligne("Période couverte", true);
            ecrivain.ligne("Du " + formater(certificat.getDateDebut())
                    + " au " + formater(certificat.getDateFin())
                    + " (" + certificat.getDureeJours() + " jour(s)).", false);
            ecrivain.espace();
            ecrivain.ligne("Fait pour servir et valoir ce que de droit.", false);
            ecrivain.espace(20);
            ecrivain.ligne("Signature du dentiste : ______________________________", false);
            ecrivain.terminer();
            document.save(cible.toFile());
        }
        return cible;
    }

    /** Ouvre un PDF généré avec l'application par défaut du système. */
    public void ouvrir(Path pdf) throws IOException {
        verifierFichier(pdf);
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("Ouverture automatique non prise en charge par ce système.");
        }
        Desktop.getDesktop().open(pdf.toFile());
    }

    /** Envoie un PDF généré à l'impression (si le système le permet). */
    public void imprimer(Path pdf) throws IOException {
        verifierFichier(pdf);
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.PRINT)) {
            throw new IOException("Impression automatique non prise en charge par ce système.");
        }
        Desktop.getDesktop().print(pdf.toFile());
    }

    // ------------------------------------------------------------------ utilitaires

    private static Path preparerDossier(String prefixe, long id) throws IOException {
        Files.createDirectories(DOSSIER);
        var nom = prefixe + "-" + id + "-" + LocalDate.now() + ".pdf";
        return DOSSIER.resolve(nom);
    }

    private static void verifierFichier(Path pdf) throws IOException {
        if (pdf == null || !Files.isRegularFile(pdf)) {
            throw new IOException("Générez d'abord le document PDF.");
        }
    }

    private static long id(Long valeur) {
        return valeur == null ? 0L : valeur;
    }

    private static String libelleStatut(Ordonnance ordonnance) {
        return ordonnance.getStatut() == null ? "—"
                : ordonnance.getStatut().getLibelle();
    }

    private static String formater(java.time.LocalDateTime date) {
        return date == null ? "—" : FORMAT_DATE_HEURE.format(date);
    }

    private static String formater(LocalDate date) {
        return date == null ? "—" : FORMAT_DATE.format(date);
    }

    private static String valeur(String texte) {
        return texte == null || texte.isBlank() ? "—" : texte;
    }

    /** Petit écrivain PDF : gère les pages, le retour à la ligne et le pied de page. */
    private static final class Ecrivain implements AutoCloseable {

        private final PDDocument document;
        private PDPage page;
        private PDPageContentStream flux;
        private float y;
        private int numeroPage;

        private Ecrivain(PDDocument document) throws IOException {
            this.document = document;
            nouvellePage();
        }

        private void nouvellePage() throws IOException {
            fermerFlux();
            page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            flux = new PDPageContentStream(document, page);
            numeroPage++;

            flux.setLineWidth(1f);
            flux.moveTo(MARGE, HAUTEUR_PAGE - 46);
            flux.lineTo(PDRectangle.A4.getWidth() - MARGE, HAUTEUR_PAGE - 46);
            flux.stroke();

            flux.beginText();
            flux.setFont(NORMAL, 8f);
            flux.newLineAtOffset(MARGE, 30);
            flux.showText("ALVELYS - Cabinet dentaire - Page " + numeroPage);
            flux.endText();

            y = HAUTEUR_PAGE - 72;
        }

        private void titre(String texte) throws IOException {
            ecrire(texte, GRAS, 17f);
            espace(8);
        }

        private void ligne(String texte, boolean gras) throws IOException {
            ecrire(texte, gras ? GRAS : NORMAL, 11f);
        }

        private void espace() throws IOException {
            espace(11);
        }

        private void espace(float pixels) throws IOException {
            y -= pixels;
            if (y < 70) nouvellePage();
        }

        private void separateur() throws IOException {
            if (y < 80) {
                nouvellePage();
            }
            flux.setLineWidth(0.5f);
            flux.moveTo(MARGE, y + 6);
            flux.lineTo(PDRectangle.A4.getWidth() - MARGE, y + 6);
            flux.stroke();
            y -= 10;
        }

        private void ecrire(String texte, PDFont font, float taille) throws IOException {
            for (var morceau : decouper(texte, font, taille)) {
                if (y < 70) nouvellePage();
                flux.beginText();
                flux.setFont(font, taille);
                flux.newLineAtOffset(MARGE, y);
                flux.showText(morceau);
                flux.endText();
                y -= taille + 5;
            }
        }

        /** Découpe une ligne en morceaux qui tiennent dans la largeur utile de la page. */
        private static List<String> decouper(String texte, PDFont font, float taille) throws IOException {
            var resultat = new ArrayList<String>();
            var courant = new StringBuilder();
            for (var mot : texte.split("\\s+")) {
                if (mot.isEmpty()) continue;
                var essai = courant.isEmpty() ? mot : courant + " " + mot;
                if (largeur(essai, font, taille) <= LARGEUR_UTILE) {
                    courant.setLength(0);
                    courant.append(essai);
                } else {
                    if (!courant.isEmpty()) {
                        resultat.add(courant.toString());
                        courant.setLength(0);
                    }
                    if (largeur(mot, font, taille) <= LARGEUR_UTILE) {
                        courant.append(mot);
                    } else {
                        var fragment = new StringBuilder();
                        for (int i = 0; i < mot.length(); i++) {
                            var candidat = fragment.toString() + mot.charAt(i);
                            if (largeur(candidat, font, taille) > LARGEUR_UTILE && !fragment.isEmpty()) {
                                resultat.add(fragment.toString());
                                fragment.setLength(0);
                            }
                            fragment.append(mot.charAt(i));
                        }
                        courant.append(fragment);
                    }
                }
            }
            resultat.add(courant.toString());
            return resultat;
        }

        private static float largeur(String texte, PDFont font, float taille) throws IOException {
            return font.getStringWidth(texte) / 1000f * taille;
        }

        private void fermerFlux() throws IOException {
            if (flux != null) {
                flux.close();
                flux = null;
            }
        }

        /** Ferme le flux courant avant l'enregistrement du document. */
        private void terminer() throws IOException {
            fermerFlux();
        }

        @Override
        public void close() throws IOException {
            fermerFlux();
        }
    }
}
