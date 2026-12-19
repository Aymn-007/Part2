package ma.alvelys.ui.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import ma.alvelys.config.ApplicationContext;
import ma.alvelys.domain.Consultation;
import ma.alvelys.domain.StatutConsultation;
import ma.alvelys.service.api.ConsultationService;
import ma.alvelys.service.security.authorization.Permission;
import ma.alvelys.shared.exception.BusinessException;
import ma.alvelys.shared.exception.ValidationException;

/**
 * Contrôleur FXML de l'écran « Consultations » (Partie 2 — soins cliniques).
 *
 * <p>La vue ne parle jamais à JDBC : elle appelle {@link ConsultationService}, obtenu via
 * {@code Session.clinique} avec le droit {@link Permission#GERER_CONSULTATIONS}. Le service
 * applique les règles métier, le repository exécute le SQL.</p>
 */
public class ConsultationController {

    private static final DateTimeFormatter AFFICHAGE_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter SAISIE_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private TableView<Consultation> tableConsultations;
    @FXML private TableColumn<Consultation, Long> colId;
    @FXML private TableColumn<Consultation, String> colPatient;
    @FXML private TableColumn<Consultation, String> colDentiste;
    @FXML private TableColumn<Consultation, LocalDateTime> colDate;
    @FXML private TableColumn<Consultation, StatutConsultation> colStatut;

    @FXML private TextField champPatient;
    @FXML private TextField champDentiste;
    @FXML private DatePicker champDate;
    @FXML private TextField champHeure;
    @FXML private ComboBox<StatutConsultation> champStatut;
    @FXML private Label labelMessage;

    private ConsultationService service;
    private Long idEnCours;

    @FXML
    private void initialize() {
        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            message("Démarrage en échec : " + context.getInitializationError(), true);
            return;
        }

        service = ma.alvelys.ui.view.Session.clinique(
                ConsultationService.class, Permission.GERER_CONSULTATIONS);
        champStatut.setItems(FXCollections.observableArrayList(StatutConsultation.values()));

        configurerColonnes();
        tableConsultations.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, selection) -> {
                    if (selection != null) remplirFormulaire(selection);
                });

        reinitialiser();
        charger();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        colPatient.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getPatientNom())));
        colDentiste.setCellValueFactory(data -> new SimpleStringProperty(valeur(data.getValue().getDentisteNom())));
        colDate.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDateConsultation()));
        colStatut.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getStatut()));

        colDate.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : AFFICHAGE_DATE.format(item));
            }
        });

        colStatut.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(StatutConsultation item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : (item == StatutConsultation.CLOTUREE ? "Clôturée" : "Brouillon"));
            }
        });
    }

    // ------------------------------------------------------------------ actions FXML

    @FXML
    private void nouvelleConsultation() {
        reinitialiser();
        champPatient.requestFocus();
        message("Nouvelle consultation : renseignez le patient, le dentiste, la date et le statut.", false);
    }

    @FXML
    private void enregistrer() {
        if (service == null) return;
        try {
            var consultation = new Consultation(
                    lireIdentifiant(champPatient, "patient"),
                    lireIdentifiant(champDentiste, "dentiste"),
                    lireDateHeure(),
                    champStatut.getValue());
            consultation.setId(idEnCours);

            if (idEnCours == null) {
                var creee = service.creer(consultation);
                message("Consultation n°" + creee.getId() + " créée.", false);
            } else {
                service.modifier(consultation);
                message("Consultation n°" + idEnCours + " mise à jour.", false);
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
    private void cloturer() {
        if (service == null) return;
        var id = identifiantSelectionne();
        if (id == null) {
            message("Sélectionnez une consultation à clôturer.", true);
            return;
        }
        try {
            service.cloturer(id);
            message("Consultation n°" + id + " clôturée.", false);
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
            message("Sélectionnez une consultation à supprimer.", true);
            return;
        }
        if (!confirmer("Supprimer définitivement la consultation n°" + id + " ?")) return;
        try {
            service.supprimer(id);
            message("Consultation n°" + id + " supprimée.", false);
            reinitialiser();
            charger();
        } catch (BusinessException e) {
            message(e.getMessage(), true);
        } catch (RuntimeException e) {
            message("Erreur inattendue : " + e.getMessage(), true);
        }
    }

    @FXML
    private void actualiser() {
        charger();
        message("Liste rechargée.", false);
    }

    // ------------------------------------------------------------------ intégration Agenda

    /**
     * Sélectionne la consultation créée ou retrouvée depuis le module Agenda.
     * Contrat public utilisé par {@code ConsultationAgendaWindow} : sélection de la ligne,
     * défilement vers celle-ci puis remplissage du formulaire.
     *
     * @param id identifiant de la consultation à afficher
     */
    public void selectionnerConsultation(long id) {
        if (service == null) throw new BusinessException("Service clinique indisponible");
        for (var consultation : tableConsultations.getItems()) {
            if (consultation.getId() != null && consultation.getId().longValue() == id) {
                tableConsultations.getSelectionModel().select(consultation);
                tableConsultations.scrollTo(consultation);
                remplirFormulaire(consultation);
                return;
            }
        }
        throw new BusinessException("Consultation introuvable dans le tableau : n°" + id);
    }

    // ------------------------------------------------------------------ tableau / formulaire

    private void charger() {
        if (service == null) return;
        try {
            tableConsultations.setItems(FXCollections.observableArrayList(service.lister()));
            tableConsultations.refresh();
        } catch (RuntimeException e) {
            message("Lecture impossible : " + e.getMessage(), true);
        }
    }

    private void remplirFormulaire(Consultation consultation) {
        idEnCours = consultation.getId();
        champPatient.setText(consultation.getPatientId() == null ? "" : consultation.getPatientId().toString());
        champDentiste.setText(consultation.getDentisteId() == null ? "" : consultation.getDentisteId().toString());
        champDate.setValue(consultation.getDateConsultation() == null
                ? null : consultation.getDateConsultation().toLocalDate());
        champHeure.setText(consultation.getDateConsultation() == null
                ? "09:00" : SAISIE_HEURE.format(consultation.getDateConsultation()));
        champStatut.setValue(consultation.getStatut());
        message("Consultation n°" + consultation.getId() + " sélectionnée.", false);
    }

    private void reinitialiser() {
        idEnCours = null;
        champPatient.clear();
        champDentiste.clear();
        champDate.setValue(LocalDate.now());
        champHeure.setText(SAISIE_HEURE.format(LocalTime.now().withSecond(0).withNano(0)));
        champStatut.setValue(StatutConsultation.BROUILLON);
        tableConsultations.getSelectionModel().clearSelection();
    }

    private Long identifiantSelectionne() {
        if (idEnCours != null) return idEnCours;
        var selection = tableConsultations.getSelectionModel().getSelectedItem();
        return selection == null ? null : selection.getId();
    }

    // ------------------------------------------------------------------ lecture des champs

    private static Long lireIdentifiant(TextField champ, String nom) {
        var texte = champ.getText() == null ? "" : champ.getText().trim();
        if (texte.isEmpty()) {
            throw new ValidationException(Map.of(nom, "L'identifiant du " + nom + " est obligatoire"));
        }
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            throw new ValidationException(Map.of(nom, "L'identifiant du " + nom + " doit être un nombre"));
        }
    }

    private LocalDateTime lireDateHeure() {
        var date = champDate.getValue();
        if (date == null) {
            throw new ValidationException(Map.of("date", "Choisissez une date de consultation"));
        }
        var texte = champHeure.getText() == null ? "" : champHeure.getText().trim();
        try {
            return LocalDateTime.of(date, LocalTime.parse(texte, SAISIE_HEURE));
        } catch (DateTimeParseException e) {
            throw new ValidationException(Map.of("heure", "Heure invalide : utilisez le format HH:mm"));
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
}
