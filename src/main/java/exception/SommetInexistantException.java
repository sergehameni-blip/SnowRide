package exception;

public class SommetInexistantException extends SnowRideException {

    public SommetInexistantException(String idSommet) {
        super("Le sommet avec l'identifiant '" + idSommet + "' n'existe pas dans le domaine.");
    }

    public SommetInexistantException(String message, Throwable cause) {
        super(message, cause);
    }
}
