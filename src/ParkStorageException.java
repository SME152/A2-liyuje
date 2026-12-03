/**
 * Thrown when the park's data cannot be saved or read back.
 *
 * <p>Storage problems are expected rather than exceptional - a file can be
 * missing, unreadable or half written - so they are checked, which forces the
 * caller to decide what to do instead of letting the program die.</p>
 */
public class ParkStorageException extends Exception {

    private static final long serialVersionUID = 1L;

    public ParkStorageException(String message) {
        super(message);
    }

    public ParkStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
