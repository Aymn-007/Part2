package ma.alvelys;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.stage.Stage;
import ma.alvelys.config.ApplicationContext;

/**
 * Point d'entrée JavaFX du dépôt autonome Partie 2.
 *
 * <p>Chaque écran clinique est chargé depuis son FXML, exactement comme dans le projet
 * principal. Un onglet permet de passer de l'un à l'autre sans quitter l'application.</p>
 */
public class Launcher extends Application {

    private static final String[] ECRANS = {
            "Consultations", "/views/consultations.fxml",
            "Actes réalisés", "/views/actes_realises.fxml",
            "Antécédents", "/views/antecedents.fxml",
            "Ordonnances", "/views/ordonnances.fxml",
            "Certificats", "/views/certificats.fxml"
    };

    @Override
    public void start(Stage stage) {
        stage.setTitle("ALVELYS — Partie 2 (Soins cliniques & Documents médicaux)");

        var context = ApplicationContext.getInstance();
        if (!context.isReady()) {
            stage.setScene(new Scene(new Label("Démarrage en échec : " + context.getInitializationError()), 720, 240));
            stage.show();
            return;
        }

        var onglets = new TabPane();
        onglets.setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
        for (int i = 0; i < ECRANS.length; i += 2) {
            onglets.getTabs().add(onglet(ECRANS[i], ECRANS[i + 1]));
        }

        var scene = new Scene(onglets, 1160, 760);
        var css = getClass().getResource("/css/part2.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private static Tab onglet(String titre, String ressource) {
        try {
            var chargeur = new FXMLLoader(Launcher.class.getResource(ressource));
            return new Tab(titre, chargeur.load());
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger l'écran " + ressource, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
