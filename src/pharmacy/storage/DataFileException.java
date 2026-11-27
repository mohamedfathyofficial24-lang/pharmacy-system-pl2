package pharmacy.storage;
// a little helper that catches RuntimeException errors to be  displayed later
public class DataFileException extends RuntimeException {
    public DataFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
