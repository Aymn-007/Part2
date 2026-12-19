package ma.alvelys.ui.controller;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import ma.alvelys.config.ApplicationContext;
import ma.alvelys.domain.Acte;
import ma.alvelys.domain.ActeRealise;
import ma.alvelys.service.api.ActeRealiseService;
import ma.alvelys.service.api.ActeService;
import ma.alvelys.service.security.authorization.Permission;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Contrôleur FXML des actes réalisés (Partie 2 — soins cliniques).
 *
 * <p>Le catalogue des actes alimente la liste déroulante ; le service applique les règles
 * métier (consultation non clôturée, acte actif, prix de référence, quantité positive).</p>
 */
public class ActesRealisesController {

    private static final DecimalFormat MONEY = new DecimalFormat(
            "#0.00", DecimalFormatSymbols.getInstance(Locale.FRANCE));

    @FXML private TableView<ActeRealise> tableActes;
    @FXML private TableColumn<ActeRealise, Long> colId;
    @FXML private TableColumn<ActeRealise, Long> colConsultation;
    @FXML private TableColumn<ActeRealise, String> colPatient;
    @FXML private TableColumn<ActeRealise, String> colActe;
    @FXML private TableColumn<ActeRealise, String> colDent;
    @FXML private TableColumn<ActeRealise, Integer> colQuantite;
    @FXML private TableColumn<ActeRealise, BigDecimal> colPrix;
    @FXML private TableColumn<ActeRealise, BigDecimal> colMontant;

    @FXML private TextField champFiltreConsultation;
    @FXML private TextField champConsultation;
    @FXML private ComboBox<Acte> champActe;
    @FXML private TextField champDent;
    @FXML private TextField champQuantite;
    @FXML private TextField champPrix;
    @FXML private Label labelTotal;
    @FXML private Label labelMessage;

    private ActeRealiseService service;
    private ActeService acteService;
    private Long idEnCours;

    @FXML
    private void initialize() {
        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            message("Démarrage en échec : " + context.getInitializationError(), true);
            return;
        }

        service = ma.alvelys.ui.view.Session.clinique(
                ActeRealiseService.class, Permission.GERER_ACTES);
        acteService = ma.alvelys.ui.view.Session.clinique(
                ActeService.class, Permission.GERER_ACTES);
        champActe.setItems(FXCollections.observableArrayList(acteService.listerActifs()));

        champActe.valueProperty().addListener((observable, ancien, acte) -> {
            if (acte != null && (champPrix.getText() == null || champPrix.getText().isBlank())) {
                champPrix.setText(acte.getPrixReference() == null
                        ? "" : acte.getPrixReference().toPlainString());
            }
        });

        configurerColonnes();
        tableActes.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) remplirFormulaire(selection);
                });

        reinitialiser();
        charger();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colConsultation.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getConsultationId()));
        colPatient.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getPatientNom())));
        colActe.setCellValueFactory(data -> new SimpleStringProperty(
                valeur(data.getValue().getActeCode()) + " — " + valeur(data.getValue().getActeLibelle())));
        colDent.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getDent())));
        colQuantite.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantite()));
        colPrix.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrixApplique()));
        colMontant.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getMontant()));

        colPrix.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : MONEY.format(item) + " MAD");
            }
        });
        colMontant.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : MONEY.format(item) + " MAD");
            }
        });
    }

    // ------------------------------------------------------------------ actions FXML

    @FXML
    private void nouveau() {
        reinitialiser();
        champConsultation.requestFocus();
        message("Nouvel acte réalisé : renseignez la consultation, l'acte, la dent et la quantité.", false);
    }

    @FXML
    private void enregistrer() {
        if (service == null) return;
        try {
            var acte = champActe.getValue();
            var acteRealise = new ActeRealise(
                    lireLong(champConsultation, "consultation"),
                    acte == null ? null : acte.getId(),
                    texteOuNull(champDent),
                    lireEntier(champQuantite),
                    lirePrix(champPrix));
            acteRealise.setId(idEnCours);

            if (idEnCours == null) {
                var cree = service.ajouter(acteRealise);
                message("Acte réalisé n°" + cree.getId() + " ajouté.", false);
            } else {
                service.modifier(acteRealise);
                message("Acte réalisé n°" + idEnCours + " mis à jour.", false);
            }
            reinitialiser();
            charger();
        } catch (BusinessException e) {
            message(e.getMessage(), true);
        } catch (RuntimeException e) {
            message("Erreur inattendue : " + e.getMessage(), true);
        }
    }

    @FXML
    private void supprimer() {
        if (service == null) return;
        var id = identifiantSelectionne();
        if (id == null) {
            message("Sélectionnez un acte réalisé à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer définitivement l'acte réalisé n°" + id + " ?")) return;
        try {
            service.supprimer(id);
            message("Acte réalisé n°" + id + " supprimé.", false);
            reinitialiser();
            charger();
        } catch (BusinessException e) {
            message(e.getMessage(), true);
        } catch (RuntimeException e) {
            message("Erreur inattendue : " + e.getMessage(), true);
        }
    }

    @FXML
    private void filtrer() {
        if (service == null) return;
        var texte = champFiltreConsultation.getText() == null
                ? "" : champFiltreConsultation.getText().trim();
        if (texte.isEmpty()) {
            charger();
            return;
        }
        try {
            long consultationId = Long.parseLong(texte);
            tableActes.setItems(FXCollections.observableArrayList(
                    service.listerParConsultation(consultationId)));
            tableActes.refresh();
            afficherTotal(consultationId);
            message("Actes de la consultation n°" + consultationId + ".", false);
        } catch (NumberFormatException e) {
            message("L'identifiant de consultation du filtre doit être un nombre.", true);
        } catch (RuntimeException e) {
            message("Filtre impossible : " + e.getMessage(), true);
        }
    }

    @FXML
    private void actualiser() {
        charger();
        message("Liste rechargée.", false);
    }

    // ------------------------------------------------------------------ tableau / formulaire

    private void charger() {
        if (service == null) return;
        try {
            tableActes.setItems(FXCollections.observableArrayList(service.lister()));
            tableActes.refresh();
            afficherTotal(null);
        } catch (RuntimeException e) {
            message("Lecture impossible : " + e.getMessage(), true);
        }
    }

    private void remplirFormulaire(ActeRealise acteRealise) {
        idEnCours = acteRealise.getId();
        champConsultation.setText(acteRealise.getConsultationId() == null
                ? "" : acteRealise.getConsultationId().toString());
        champActe.setValue(champActe.getItems().stream()
                .filter(acte -> acte.getId() != null && acte.getId().equals(acteRealise.getActeId()))
                .findFirst().orElse(null));
        champDent.setText(valeur(acteRealise.getDent()));
        champQuantite.setText(String.valueOf(acteRealise.getQuantite()));
        champPrix.setText(acteRealise.getPrixApplique() == null
                ? "" : acteRealise.getPrixApplique().toPlainString());
        afficherTotal(acteRealise.getConsultationId());
        message("Acte réalisé n°" + acteRealise.getId() + " sélectionné.", false);
    }

    private void reinitialiser() {
        idEnCours = null;
        champConsultation.clear();
        champActe.setValue(null);
        champDent.clear();
        champQuantite.setText("1");
        champPrix.clear();
        tableActes.getSelectionModel().clearSelection();
        afficherTotal(null);
    }

    private void afficherTotal(Long consultationId) {
        if (labelTotal == null) return;
        if (consultationId == null || service == null) {
            labelTotal.setText("0,00 MAD");
            return;
        }
        try {
            labelTotal.setText(MONEY.format(service.total(consultationId)) + " MAD");
        } catch (RuntimeException e) {
            labelTotal.setText("—");
        }
    }

    private Long identifiantSelectionne() {
        if (idEnCours != null) return idEnCours;
        var selection = tableActes.getSelectionModel().getSelectedItem();
        return selection == null ? null : selection.getId();
    }

    // ------------------------------------------------------------------ lecture des champs

    private static Long lireLong(TextField champ, String nom) {
        var texte = champ.getText() == null ? "" : champ.getText().trim();
        if (texte.isEmpty()) {
            throw new ValidationException(Map.of(nom, "L'identifiant est obligatoire"));
        }
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            throw new ValidationException(Map.of(nom, "L'identifiant doit être un nombre"));
        }
    }

    private static int lireEntier(TextField champ) {
        var texte = champ.getText() == null ? "" : champ.getText().trim();
        if (texte.isEmpty()) {
            throw new ValidationException(Map.of("quantite", "La quantité est obligatoire"));
        }
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new ValidationException(Map.of("quantite", "La quantité doit être un nombre entier"));
        }
    }

    private static BigDecimal lirePrix(TextField champ) {
        var texte = champ.getText() == null ? "" : champ.getText().trim().replace(',', '.');
        if (texte.isEmpty()) return null; // le service reprend le prix de référence de l'acte
        try {
            return new BigDecimal(texte);
        } catch (NumberFormatException e) {
            throw new ValidationException(Map.of("prixApplique", "Le prix doit être un nombre (ex. 200.00)"));
        }
    }

    // ------------------------------------------------------------------ utilitaires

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

    private static String texteOuNull(TextField champ) {
        var texte = champ.getText() == null ? "" : champ.getText().trim();
        return texte.isEmpty() ? null : texte;
    }
}
