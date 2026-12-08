package exception;

public class SnowRideException extends RuntimeException {

    public SnowRideException(String message) {
        super(message);
    }

    public SnowRideException(String message, Throwable cause) {
        super(message, cause);
    }
}
