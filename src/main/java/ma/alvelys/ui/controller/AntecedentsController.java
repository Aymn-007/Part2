package ma.alvelys.ui.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import ma.alvelys.config.ApplicationContext;
import ma.alvelys.domain.Antecedent;
import ma.alvelys.domain.DossierAntecedent;
import ma.alvelys.domain.NiveauRisque;
import ma.alvelys.service.api.AntecedentService;
import ma.alvelys.service.api.DossierAntecedentService;
import ma.alvelys.service.security.authorization.Permission;
import ma.alvelys.shared.exception.BusinessException;

/**
 * Contrôleur FXML des antécédents médicaux (Partie 2).
 *
 * <p>Deux volets : le catalogue des antécédents (création / modification / suppression)
 * et les antécédents rattachés au dossier médical d'un patient (affectation / retrait).</p>
 */
public class AntecedentsController {

    // Catalogue
    @FXML private TableView<Antecedent> tableCatalogue;
    @FXML private TableColumn<Antecedent, Long> colCatId;
    @FXML private TableColumn<Antecedent, String> colCatLibelle;
    @FXML private TableColumn<Antecedent, String> colCatCategorie;
    @FXML private TableColumn<Antecedent, Boolean> colCatActif;
    @FXML private TextField champLibelle;
    @FXML private TextField champCategorie;
    @FXML private CheckBox champActif;

    // Antécédents du patient
    @FXML private TextField champPatientFiltre;
    @FXML private TableView<DossierAntecedent> tablePatient;
    @FXML private TableColumn<DossierAntecedent, String> colPatientAntecedent;
    @FXML private TableColumn<DossierAntecedent, String> colPatientCategorie;
    @FXML private TableColumn<DossierAntecedent, String> colPatientRisque;
    @FXML private TableColumn<DossierAntecedent, String> colPatientCommentaire;
    @FXML private TextField champPatient;
    @FXML private ComboBox<Antecedent> champAntecedent;
    @FXML private ComboBox<NiveauRisque> champRisque;
    @FXML private TextField champCommentaire;

    @FXML private Label labelMessage;

    private AntecedentService antecedentService;
    private DossierAntecedentService dossierService;

    private Long catalogueId;
    private Long patientDossierId;
    private Long patientAntecedentId;

    @FXML
    private void initialize() {
        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            message("Démarrage en échec : " + context.getInitializationError(), true);
            return;
        }

        antecedentService = ma.alvelys.ui.view.Session.clinique(
                AntecedentService.class, Permission.GERER_DOSSIERS_MEDICAUX);
        dossierService = ma.alvelys.ui.view.Session.clinique(
                DossierAntecedentService.class, Permission.GERER_DOSSIERS_MEDICAUX);

        champRisque.setItems(FXCollections.observableArrayList(NiveauRisque.values()));
        champRisque.setValue(NiveauRisque.MOYEN);

        configurerColonnes();
        chargerCatalogue();
        chargerCombos();

        tableCatalogue.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) remplirCatalogue(selection);
                });
        tablePatient.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) remplirPatient(selection);
                });

        reinitialiserCatalogue();
        reinitialiserPatient();
    }

    private void configurerColonnes() {
        colCatId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colCatLibelle.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getLibelle())));
        colCatCategorie.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getCategorie())));
        colCatActif.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().isActif()));
        colCatActif.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : (item ? "Oui" : "Non"));
            }
        });

        colPatientAntecedent.setCellValueFactory(data -> new SimpleStringProperty(
                valeur(data.getValue().getAntecedentLibelle())));
        colPatientCategorie.setCellValueFactory(data -> new SimpleStringProperty(
                valeur(data.getValue().getAntecedentCategorie())));
        colPatientRisque.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNiveauRisque() == null ? "" : data.getValue().getNiveauRisque().getLibelle()));
        colPatientCommentaire.setCellValueFactory(data -> new SimpleStringProperty(
                valeur(data.getValue().getCommentaire())));
    }

    // ------------------------------------------------------------------ catalogue

    @FXML
    private void nouveauCatalogue() {
        reinitialiserCatalogue();
        champLibelle.requestFocus();
        message("Nouvel antécédent : renseignez le libellé et la catégorie.", false);
    }

    @FXML
    private void enregistrerCatalogue() {
        if (antecedentService == null) return;
        try {
            var antecedent = new Antecedent(
                    champLibelle.getText(),
                    champCategorie.getText(),
                    champActif.isSelected());
            antecedent.setId(catalogueId);

            if (catalogueId == null) {
                var cree = antecedentService.creer(antecedent);
                message("Antécédent n°" + cree.getId() + " ajouté au catalogue.", false);
            } else {
                antecedentService.modifier(antecedent);
                message("Antécédent n°" + catalogueId + " mis à jour.", false);
            }
            reinitialiserCatalogue();
            chargerCatalogue();
            chargerCombos();
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void supprimerCatalogue() {
        if (antecedentService == null) return;
        var id = catalogueId;
        if (id == null && tableCatalogue.getSelectionModel().getSelectedItem() != null) {
            id = tableCatalogue.getSelectionModel().getSelectedItem().getId();
        }
        if (id == null) {
            message("Sélectionnez un antécédent à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer définitivement l'antécédent n°" + id + " du catalogue ?")) {
            return;
        }
        try {
            antecedentService.supprimer(id);
            message("Antécédent n°" + id + " supprimé.", false);
            reinitialiserCatalogue();
            chargerCatalogue();
            chargerCombos();
        } catch (RuntimeException e) {
            message("Suppression impossible : " + e.getMessage(), true);
        }
    }

    private void remplirCatalogue(Antecedent antecedent) {
        catalogueId = antecedent.getId();
        champLibelle.setText(valeur(antecedent.getLibelle()));
        champCategorie.setText(valeur(antecedent.getCategorie()));
        champActif.setSelected(antecedent.isActif());
        message("Antécédent n°" + catalogueId + " sélectionné.", false);
    }

    private void reinitialiserCatalogue() {
        catalogueId = null;
        champLibelle.clear();
        champCategorie.clear();
        champActif.setSelected(true);
        tableCatalogue.getSelectionModel().clearSelection();
    }

    private void chargerCatalogue() {
        if (antecedentService == null) return;
        try {
            tableCatalogue.setItems(FXCollections.observableArrayList(antecedentService.lister()));
            tableCatalogue.refresh();
        } catch (RuntimeException e) {
            message("Lecture du catalogue impossible : " + e.getMessage(), true);
        }
    }

    private void chargerCombos() {
        if (antecedentService == null) return;
        champAntecedent.setItems(FXCollections.observableArrayList(antecedentService.listerActifs()));
    }

    // ------------------------------------------------------------------ antécédents du patient

    @FXML
    private void chargerPatient() {
        if (dossierService == null) return;
        var patientId = lireLong(champPatientFiltre, "patient");
        if (patientId == null) {
            message("Saisissez l'identifiant du patient à charger.", true);
            return;
        }
        try {
            tablePatient.setItems(FXCollections.observableArrayList(dossierService.listerParPatient(patientId)));
            champPatient.setText(String.valueOf(patientId));
            message("Antécédents du patient n°" + patientId + " chargés.", false);
        } catch (RuntimeException e) {
            message("Chargement impossible : " + e.getMessage(), true);
        }
    }

    @FXML
    private void affecter() {
        if (dossierService == null) return;
        try {
            var patientId = lireLong(champPatient, "patient");
            var antecedent = champAntecedent.getValue();
            var dossierAntecedent = new DossierAntecedent();
            dossierAntecedent.setPatientId(patientId);
            dossierAntecedent.setAntecedentId(antecedent == null ? null : antecedent.getId());
            dossierAntecedent.setNiveauRisque(champRisque.getValue());
            dossierAntecedent.setCommentaire(champCommentaire.getText());

            dossierService.affecterPourPatient(dossierAntecedent);
            message("Antécédent affecté au patient n°" + patientId + ".", false);
            rechargerPatient(patientId);
        } catch (BusinessException e) {
            message(e.getMessage(), true);
        } catch (RuntimeException e) {
            message("Affectation impossible : " + e.getMessage(), true);
        }
    }

    @FXML
    private void modifierPatient() {
        if (dossierService == null) return;
        if (patientDossierId == null || patientAntecedentId == null) {
            message("Sélectionnez un antécédent du patient à modifier.", true);
            return;
        }
        try {
            var dossierAntecedent = new DossierAntecedent();
            dossierAntecedent.setDossierId(patientDossierId);
            dossierAntecedent.setAntecedentId(patientAntecedentId);
            dossierAntecedent.setNiveauRisque(champRisque.getValue());
            dossierAntecedent.setCommentaire(champCommentaire.getText());

            dossierService.modifier(dossierAntecedent);
            message("Antécédent du patient mis à jour.", false);
            rechargerPatient(lireLong(champPatient, "patient"));
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void retirer() {
        if (dossierService == null) return;
        if (patientDossierId == null || patientAntecedentId == null) {
            message("Sélectionnez un antécédent du patient à retirer.", true);
            return;
        }
        if (!confirmer("Retirer cet antécédent du dossier du patient ?")) {
            return;
        }
        try {
            dossierService.retirer(patientDossierId, patientAntecedentId);
            message("Antécédent retiré du dossier du patient.", false);
            rechargerPatient(lireLong(champPatient, "patient"));
        } catch (RuntimeException e) {
            message("Retrait impossible : " + e.getMessage(), true);
        }
    }

    private void remplirPatient(DossierAntecedent dossierAntecedent) {
        patientDossierId = dossierAntecedent.getDossierId();
        patientAntecedentId = dossierAntecedent.getAntecedentId();
        if (dossierAntecedent.getPatientId() != null) {
            champPatient.setText(String.valueOf(dossierAntecedent.getPatientId()));
        }
        champAntecedent.setValue(champAntecedent.getItems().stream()
                .filter(a -> a.getId() != null && a.getId().equals(dossierAntecedent.getAntecedentId()))
                .findFirst().orElse(null));
        champRisque.setValue(dossierAntecedent.getNiveauRisque());
        champCommentaire.setText(valeur(dossierAntecedent.getCommentaire()));
        message("Antécédent sélectionné : " + valeur(dossierAntecedent.getAntecedentLibelle()), false);
    }

    private void reinitialiserPatient() {
        patientDossierId = null;
        patientAntecedentId = null;
        champAntecedent.setValue(null);
        champRisque.setValue(NiveauRisque.MOYEN);
        champCommentaire.clear();
        tablePatient.getSelectionModel().clearSelection();
    }

    private void rechargerPatient(Long patientId) {
        if (patientId == null || dossierService == null) return;
        tablePatient.setItems(FXCollections.observableArrayList(dossierService.listerParPatient(patientId)));
        tablePatient.refresh();
        reinitialiserPatient();
    }

    // ------------------------------------------------------------------ utilitaires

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

    private boolean confirmer(String question) {
        var confirmation = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText(null);
        return confirmation.showAndWait().filter(bouton -> bouton == ButtonType.YES).isPresent();
    }

    private void message(String texte, boolean erreur) {
        labelMessage.setText(texte == null ? "" : texte);
        labelMessage.setStyle(erreur ? "-fx-text-fill: #D93025;" : "-fx-text-fill: #22A06B;");
    }

    private static String valeur(String texte) {
        return texte == null ? "" : texte;
    }
}
