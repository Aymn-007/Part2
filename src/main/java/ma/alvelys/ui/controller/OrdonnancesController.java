package ma.alvelys.ui.controller;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import ma.alvelys.config.ApplicationContext;
import ma.alvelys.domain.LigneOrdonnance;
import ma.alvelys.domain.Medicament;
import ma.alvelys.domain.Ordonnance;
import ma.alvelys.service.api.MedicamentService;
import ma.alvelys.service.api.OrdonnanceService;
import ma.alvelys.service.impl.DocumentPdfService;
import ma.alvelys.service.security.authorization.Permission;

/**
 * Contrôleur FXML du module Ordonnances (Partie 2, M5).
 *
 * <p>Deux volets : l'en-tête de l'ordonnance (cycle BROUILLON → EMISE) et ses lignes de
 * prescription. Le service applique les règles métier ; ce contrôleur ne fait jamais de SQL.
 * Le document peut être exporté en PDF puis ouvert ou imprimé.</p>
 */
public class OrdonnancesController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TableView<Ordonnance> tableOrdonnances;
    @FXML private TableColumn<Ordonnance, Long> colId;
    @FXML private TableColumn<Ordonnance, Long> colConsultation;
    @FXML private TableColumn<Ordonnance, String> colPatient;
    @FXML private TableColumn<Ordonnance, String> colDentiste;
    @FXML private TableColumn<Ordonnance, LocalDateTime> colEmission;
    @FXML private TableColumn<Ordonnance, String> colStatut;
    @FXML private TextField champFiltreConsultation;

    @FXML private TextField champConsultation;
    @FXML private TextField champDentiste;
    @FXML private TextArea champRecommandations;
    @FXML private Label labelStatut;

    @FXML private TableView<LigneOrdonnance> tableLignes;
    @FXML private TableColumn<LigneOrdonnance, Long> colLigneId;
    @FXML private TableColumn<LigneOrdonnance, String> colMedicament;
    @FXML private TableColumn<LigneOrdonnance, String> colPosologie;
    @FXML private TableColumn<LigneOrdonnance, String> colFrequence;
    @FXML private TableColumn<LigneOrdonnance, String> colDuree;
    @FXML private TableColumn<LigneOrdonnance, String> colInstructions;

    @FXML private ComboBox<Medicament> champMedicament;
    @FXML private TextField champPosologie;
    @FXML private TextField champFrequence;
    @FXML private TextField champDuree;
    @FXML private TextField champInstructions;

    @FXML private Label labelMessage;
    @FXML private Label labelPdf;

    private OrdonnanceService service;
    private MedicamentService medicamentService;
    private DocumentPdfService pdfService;

    private Long idEnCours;
    private Long ligneEnCours;
    private Path pdfCourant;

    @FXML
    private void initialize() {
        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            message("Démarrage en échec : " + context.getInitializationError(), true);
            return;
        }
        service = ma.alvelys.ui.view.Session.clinique(OrdonnanceService.class, Permission.GERER_ORDONNANCES);
        medicamentService = ma.alvelys.ui.view.Session.clinique(MedicamentService.class, Permission.GERER_ORDONNANCES);
        pdfService = context.getBean(DocumentPdfService.class);

        champMedicament.setItems(FXCollections.observableArrayList(medicamentService.listerActifs()));

        configurerColonnes();
        tableOrdonnances.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) selectionner(selection);
                });
        tableLignes.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) remplirLigne(selection);
                });

        reinitialiser();
        charger();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colConsultation.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getConsultationId()));
        colPatient.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getPatientNom())));
        colDentiste.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getDentisteNom())));
        colEmission.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDateEmission()));
        colEmission.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : FORMAT_DATE.format(item));
            }
        });
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatut() == null ? "" : data.getValue().getStatut().getLibelle()));

        colLigneId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colMedicament.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getMedicamentNom())));
        colPosologie.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getPosologie())));
        colFrequence.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getFrequence())));
        colDuree.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getDuree())));
        colInstructions.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getInstructions())));
    }

    // ------------------------------------------------------------------ en-tête ordonnance

    @FXML
    private void nouvelleOrdonnance() {
        reinitialiser();
        champConsultation.requestFocus();
        message("Nouvelle ordonnance : indiquez la consultation, le dentiste et les recommandations.", false);
    }

    @FXML
    private void enregistrer() {
        if (service == null) return;
        try {
            var ordonnance = new Ordonnance(
                    lireLong(champConsultation, "consultationId"),
                    lireLong(champDentiste, "dentisteId"),
                    null, null, champRecommandations.getText());
            ordonnance.setId(idEnCours);

            if (idEnCours == null) {
                var creee = service.creer(ordonnance);
                idEnCours = creee.getId();
                message("Ordonnance n°" + idEnCours + " créée en brouillon.", false);
            } else {
                service.modifier(ordonnance);
                message("Ordonnance n°" + idEnCours + " mise à jour.", false);
            }
            charger();
            chargerLignes(idEnCours);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void emettre() {
        if (service == null) return;
        var id = idSelectionne();
        if (id == null) {
            message("Sélectionnez une ordonnance à émettre.", true);
            return;
        }
        try {
            var emise = service.emettre(id);
            message("Ordonnance n°" + id + " émise (statut : " + emise.getStatut().getLibelle() + ").", false);
            charger();
            chargerLignes(id);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void supprimer() {
        if (service == null) return;
        var id = idSelectionne();
        if (id == null) {
            message("Sélectionnez une ordonnance à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer définitivement l'ordonnance n°" + id + " et ses lignes ?")) return;
        try {
            service.supprimer(id);
            message("Ordonnance n°" + id + " supprimée.", false);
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
            tableOrdonnances.setItems(FXCollections.observableArrayList(liste));
            tableOrdonnances.refresh();
            message(liste.size() + " ordonnance(s) affichée(s).", false);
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

    // ------------------------------------------------------------------ lignes de prescription

    @FXML
    private void ajouterLigne() {
        if (service == null) return;
        var ordonnanceId = idSelectionne();
        if (ordonnanceId == null) {
            message("Sélectionnez d'abord une ordonnance.", true);
            return;
        }
        try {
            var medicament = champMedicament.getValue();
            var ligne = new LigneOrdonnance(
                    ordonnanceId,
                    medicament == null ? null : medicament.getId(),
                    champPosologie.getText(), champFrequence.getText(),
                    champDuree.getText(), champInstructions.getText());
            var creee = service.ajouterLigne(ligne);
            message("Ligne n°" + creee.getId() + " ajoutée à l'ordonnance n°" + ordonnanceId + ".", false);
            reinitialiserLigne();
            chargerLignes(ordonnanceId);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void modifierLigne() {
        if (service == null) return;
        if (ligneEnCours == null) {
            message("Sélectionnez une ligne de prescription à modifier.", true);
            return;
        }
        var ordonnanceId = idSelectionne();
        try {
            var medicament = champMedicament.getValue();
            var ligne = new LigneOrdonnance(
                    ordonnanceId, medicament == null ? null : medicament.getId(),
                    champPosologie.getText(), champFrequence.getText(),
                    champDuree.getText(), champInstructions.getText());
            ligne.setId(ligneEnCours);
            service.modifierLigne(ligne);
            message("Ligne n°" + ligneEnCours + " mise à jour.", false);
            reinitialiserLigne();
            chargerLignes(ordonnanceId);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void supprimerLigne() {
        if (service == null || ligneEnCours == null) {
            message("Sélectionnez une ligne de prescription à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer la ligne de prescription n°" + ligneEnCours + " ?")) return;
        try {
            var ordonnanceId = idSelectionne();
            service.supprimerLigne(ligneEnCours);
            message("Ligne n°" + ligneEnCours + " supprimée.", false);
            reinitialiserLigne();
            chargerLignes(ordonnanceId);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    // ------------------------------------------------------------------ PDF

    @FXML
    private void genererPdf() {
        if (service == null || pdfService == null) return;
        var ordonnance = tableOrdonnances.getSelectionModel().getSelectedItem();
        if (ordonnance == null || ordonnance.getId() == null) {
            message("Sélectionnez une ordonnance à exporter.", true);
            return;
        }
        try {
            pdfCourant = pdfService.genererOrdonnance(ordonnance, service.listerLignes(ordonnance.getId()));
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

    // ------------------------------------------------------------------ chargement / formulaire

    private void charger() {
        if (service == null) return;
        try {
            tableOrdonnances.setItems(FXCollections.observableArrayList(service.lister()));
            tableOrdonnances.refresh();
        } catch (RuntimeException e) {
            message("Lecture impossible : " + e.getMessage(), true);
        }
    }

    private void chargerLignes(Long ordonnanceId) {
        if (service == null || ordonnanceId == null) {
            tableLignes.setItems(FXCollections.observableArrayList());
            return;
        }
        try {
            tableLignes.setItems(FXCollections.observableArrayList(service.listerLignes(ordonnanceId)));
            tableLignes.refresh();
        } catch (RuntimeException e) {
            message("Lecture des lignes impossible : " + e.getMessage(), true);
        }
    }

    private void selectionner(Ordonnance ordonnance) {
        idEnCours = ordonnance.getId();
        champConsultation.setText(String.valueOf(valeur(ordonnance.getConsultationId())));
        champDentiste.setText(String.valueOf(valeur(ordonnance.getDentisteId())));
        champRecommandations.setText(valeur(ordonnance.getRecommandations()));
        labelStatut.setText(ordonnance.getStatut() == null ? "—" : ordonnance.getStatut().getLibelle());
        reinitialiserLigne();
        chargerLignes(idEnCours);
        message("Ordonnance n°" + idEnCours + " sélectionnée.", false);
    }

    private void remplirLigne(LigneOrdonnance ligne) {
        ligneEnCours = ligne.getId();
        champMedicament.setValue(champMedicament.getItems().stream()
                .filter(m -> m.getId() != null && m.getId().equals(ligne.getMedicamentId()))
                .findFirst().orElse(null));
        champPosologie.setText(valeur(ligne.getPosologie()));
        champFrequence.setText(valeur(ligne.getFrequence()));
        champDuree.setText(valeur(ligne.getDuree()));
        champInstructions.setText(valeur(ligne.getInstructions()));
        message("Ligne n°" + ligneEnCours + " sélectionnée.", false);
    }

    private void reinitialiser() {
        idEnCours = null;
        ligneEnCours = null;
        pdfCourant = null;
        champConsultation.clear();
        champDentiste.clear();
        champRecommandations.clear();
        labelStatut.setText("—");
        labelPdf.setText("Aucun PDF généré");
        reinitialiserLigne();
        tableOrdonnances.getSelectionModel().clearSelection();
        tableLignes.setItems(FXCollections.observableArrayList());
    }

    private void reinitialiserLigne() {
        ligneEnCours = null;
        champMedicament.setValue(null);
        champPosologie.clear();
        champFrequence.clear();
        champDuree.clear();
        champInstructions.clear();
        tableLignes.getSelectionModel().clearSelection();
    }

    // ------------------------------------------------------------------ utilitaires

    private Long idSelectionne() {
        if (idEnCours != null) return idEnCours;
        var selection = tableOrdonnances.getSelectionModel().getSelectedItem();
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
