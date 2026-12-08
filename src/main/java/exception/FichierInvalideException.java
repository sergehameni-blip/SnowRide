package exception;

public class FichierInvalideException extends SnowRideException {

    private final int ligne;

    public FichierInvalideException(String nomFichier, int ligne, String message) {
        super("Fichier '" + nomFichier + "', ligne " + ligne + " : " + message);
        this.ligne = ligne;
    }

    public FichierInvalideException(String nomFichier, int ligne, String message, Throwable cause) {
        super("Fichier '" + nomFichier + "', ligne " + ligne + " : " + message, cause);
        this.ligne = ligne;
    }

    public FichierInvalideException(String message) {
        super(message);
        this.ligne = -1;
    }

    public FichierInvalideException(String message, Throwable cause) {
        super(message, cause);
        this.ligne = -1;
    }

    public int getLigne() {
        return ligne;
    }
}
