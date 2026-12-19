package ma.alvelys.ui.view;

import ma.alvelys.config.ApplicationContext;
import ma.alvelys.service.security.authorization.Permission;

/**
 * Accès aux services cliniques pour l'application autonome.
 *
 * <p>Le dépôt autonome n'embarque pas le module d'authentification du projet principal :
 * les écrans Partie 2 sont donc ouverts directement. Le paramètre {@code droit} conserve
 * le contrat d'appel utilisé par {@code HomeController} et par les cinq contrôleurs FXML.</p>
 */
public final class Session {

    private Session() {
    }

    /** Retourne le service clinique enregistré pour le type demandé. */
    public static <T> T clinique(Class<T> type, Permission droit) {
        if (type == null) throw new IllegalArgumentException("Le type de service est obligatoire");
        if (droit == null) throw new IllegalArgumentException("Le droit est obligatoire");
        return ApplicationContext.getInstance().getBean(type);
    }
}
