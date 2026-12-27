package exception;

public class DomaineNonChargeException extends SnowRideException {

    public DomaineNonChargeException() {
        super("Aucun domaine skiable n'est charge. Veuillez selectionner un domaine d'abord.");
    }

    public DomaineNonChargeException(String message) {
        super(message);
    }
}
