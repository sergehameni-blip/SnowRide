package exception;

public class DomaineNonChargeException extends SnowRideException {

    public DomaineNonChargeException() {
        super("Aucun domaine skiable n'est chargé. Veuillez sélectionner un domaine d'abord.");
    }

    /**
     * Construit une DomaineNonChargeException avec un message personnalisé.
     *
     * @param message le message décrivant l'erreur
     */
    public DomaineNonChargeException(String message) {
        super(message);
    }
}
