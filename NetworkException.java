public class NetworkException extends Exception {

    public enum ErrorType {
        CONNECTION_FAILED,
        SEND_FAILED,
        RECEIVE_FAILED,
        TIMEOUT
    }

    private ErrorType type;

    public NetworkException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }

    public NetworkException(ErrorType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public ErrorType getType() {
        return type;
    }
}
