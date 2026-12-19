package ma.alvelys.ui.controller;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import ma.alvelys.config.ApplicationContext;
import ma.alvelys.domain.Certificat;
import ma.alvelys.service.api.CertificatService;
import ma.alvelys.service.impl.DocumentPdfService;
import ma.alvelys.service.security.authorization.Permission;

/**
 * Contrôleur FXML du module Certificats médicaux (Partie 2, M6).
 *
 * <p>Le service garantit la présence et la cohérence des dates (fin ≥ début) ainsi que
 * l'existence de la consultation. Le certificat peut être exporté en PDF puis ouvert ou imprimé.</p>
 */
public class CertificatsController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TableView<Certificat> tableCertificats;
    @FXML private TableColumn<Certificat, Long> colId;
    @FXML private TableColumn<Certificat, Long> colConsultation;
    @FXML private TableColumn<Certificat, String> colPatient;
    @FXML private TableColumn<Certificat, String> colDentiste;
    @FXML private TableColumn<Certificat, LocalDate> colDebut;
    @FXML private TableColumn<Certificat, LocalDate> colFin;
    @FXML private TableColumn<Certificat, Long> colDuree;
    @FXML private TableColumn<Certificat, String> colMotif;
    @FXML private TableColumn<Certificat, LocalDate> colEmission;
    @FXML private TextField champFiltreConsultation;

    @FXML private TextField champConsultation;
    @FXML private DatePicker champDebut;
    @FXML private DatePicker champFin;
    @FXML private DatePicker champEmission;
    @FXML private TextArea champMotif;

    @FXML private Label labelMessage;
    @FXML private Label labelPdf;

    private CertificatService service;
    private DocumentPdfService pdfService;
    private Long idEnCours;
    private Path pdfCourant;

    @FXML
    private void initialize() {
        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            message("Démarrage en échec : " + context.getInitializationError(), true);
            return;
        }
        service = ma.alvelys.ui.view.Session.clinique(CertificatService.class, Permission.GERER_CERTIFICATS);
        pdfService = context.getBean(DocumentPdfService.class);

        configurerColonnes();
        tableCertificats.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) selectionner(selection);
                });

        reinitialiser();
        charger();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colConsultation.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getConsultationId()));
        colPatient.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getPatientNom())));
        colDentiste.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getDentisteNom())));
        colDebut.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDateDebut()));
        colFin.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDateFin()));
        colDuree.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDureeJours()));
        colMotif.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getMotif())));
        colEmission.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDateEmission()));

        for (var date : java.util.List.of(colDebut, colFin, colEmission)) {
            date.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
                @Override
                protected void updateItem(LocalDate item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : FORMAT_DATE.format(item));
                }
            });
        }
    }

    // ------------------------------------------------------------------ actions

    @FXML
    private void nouveauCertificat() {
        reinitialiser();
        champConsultation.requestFocus();
        message("Nouveau certificat : indiquez la consultation, les dates et le motif.", false);
    }

    @FXML
    private void enregistrer() {
        if (service == null) return;
        try {
            var certificat = new Certificat(
                    lireLong(champConsultation, "consultationId"),
                    champDebut.getValue(), champFin.getValue(),
                    champMotif.getText(), champEmission.getValue());
            certificat.setId(idEnCours);

            if (idEnCours == null) {
                var cree = service.creer(certificat);
                idEnCours = cree.getId();
                message("Certificat n°" + idEnCours + " créé.", false);
            } else {
                service.modifier(certificat);
                message("Certificat n°" + idEnCours + " mis à jour.", false);
            }
            charger();
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void supprimer() {
        if (service == null) return;
        var id = idSelectionne();
        if (id == null) {
            message("Sélectionnez un certificat à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer définitivement le certificat n°" + id + " ?")) return;
        try {
            service.supprimer(id);
            message("Certificat n°" + id + " supprimé.", false);
            reinitialiser();
            charger();
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void filtrer() {
        if (service == null) return;
        var texte = champFiltreConsultation.getText() == null ? "" : champFiltreConsultation.getText().trim();
        try {
            var liste = texte.isEmpty()
                    ? service.lister()
                    : service.listerParConsultation(lireLong(champFiltreConsultation, "consultationId"));
            tableCertificats.setItems(FXCollections.observableArrayList(liste));
            tableCertificats.refresh();
            message(liste.size() + " certificat(s) affiché(s).", false);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void actualiser() {
        reinitialiser();
        charger();
        message("Liste rechargée depuis MySQL.", false);
    }

    // ------------------------------------------------------------------ PDF

    @FXML
    private void genererPdf() {
        if (service == null || pdfService == null) return;
        var certificat = tableCertificats.getSelectionModel().getSelectedItem();
        if (certificat == null || certificat.getId() == null) {
            message("Sélectionnez un certificat à exporter.", true);
            return;
        }
        try {
            pdfCourant = pdfService.genererCertificat(certificat);
            labelPdf.setText(pdfCourant.toString());
            message("PDF généré : " + pdfCourant.getFileName(), false);
        } catch (Exception e) {
            message("Génération PDF impossible : " + e.getMessage(), true);
        }
    }

    @FXML
    private void ouvrirPdf() {
        try {
            pdfService.ouvrir(pdfCourant);
            message("Document ouvert.", false);
        } catch (Exception e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void imprimerPdf() {
        try {
            pdfService.imprimer(pdfCourant);
            message("Document envoyé à l'impression.", false);
        } catch (Exception e) {
            message(e.getMessage(), true);
        }
    }

    // ------------------------------------------------------------------ formulaire

    private void charger() {
        if (service == null) return;
        try {
            tableCertificats.setItems(FXCollections.observableArrayList(service.lister()));
            tableCertificats.refresh();
        } catch (RuntimeException e) {
            message("Lecture impossible : " + e.getMessage(), true);
        }
    }

    private void selectionner(Certificat certificat) {
        idEnCours = certificat.getId();
        champConsultation.setText(String.valueOf(valeur(certificat.getConsultationId())));
        champDebut.setValue(certificat.getDateDebut());
        champFin.setValue(certificat.getDateFin());
        champEmission.setValue(certificat.getDateEmission());
        champMotif.setText(valeur(certificat.getMotif()));
        message("Certificat n°" + idEnCours + " sélectionné.", false);
    }

    private void reinitialiser() {
        idEnCours = null;
        pdfCourant = null;
        champConsultation.clear();
        champDebut.setValue(null);
        champFin.setValue(null);
        champEmission.setValue(null);
        champMotif.clear();
        labelPdf.setText("Aucun PDF généré");
        tableCertificats.getSelectionModel().clearSelection();
    }

    // ------------------------------------------------------------------ utilitaires

    private Long idSelectionne() {
        if (idEnCours != null) return idEnCours;
        var selection = tableCertificats.getSelectionModel().getSelectedItem();
        return selection == null ? null : selection.getId();
    }

    private static Long lireLong(TextField champ, String nom) {
        var texte = champ.getText() == null ? "" : champ.getText().trim();
        if (texte.isEmpty()) return null;
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            throw new ma.alvelys.shared.exception.ValidationException(
                    java.util.Map.of(nom, "L'identifiant doit être un nombre"));
        }
    }

    private static String valeur(Object valeur) {
        return valeur == null ? "" : String.valueOf(valeur);
    }

    private boolean confirmer(String question) {
        var confirmation = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText(null);
        return confirmation.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private void message(String texte, boolean erreur) {
        labelMessage.setText(texte == null ? "" : texte);
        labelMessage.setStyle(erreur ? "-fx-text-fill: #D93025;" : "-fx-text-fill: #22A06B;");
    }
}
