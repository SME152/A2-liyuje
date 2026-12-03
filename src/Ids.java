/**
 * Checks shared by every class that issues a numeric identifier.
 *
 * <p>People and attractions both promise that their id consists of digits only,
 * and a visitor typing "20A" into the gate system should be refused the same
 * way whether the bad value arrives as a person id or an attraction id. Keeping
 * the rule in one place means the message and the rule cannot drift apart.</p>
 */
public final class Ids {

    /** Utility class: never instantiated. */
    private Ids() {
    }

    /**
     * Returns the id without surrounding spaces.
     *
     * @param label which kind of id this is, used in the error message
     * @param value the raw id
     * @throws IllegalArgumentException if the id is missing or not all digits
     */
    public static String requireNumeric(String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required");
        }
        String trimmed = value.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException(label + " must be digits only: " + value);
            }
        }
        return trimmed;
    }
}
