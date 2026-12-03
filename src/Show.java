/**
 * A show: a performance in front of whoever turns up.
 *
 * <p>A show is an attraction like a ride, but it is not inspectable and its
 * stage can be empty without the show being cancelled, which the cycle rule
 * added later will make use of. What it adds here is the length of the
 * performance, the only detail that differs from the shared attraction state.</p>
 */
public class Show extends Attraction {

    private static final int MAX_DURATION_MINUTES = 180;

    private final int durationMinutes;

    public Show(String id, String name, int seatsPerCycle, int durationMinutes) {
        super(id, name, seatsPerCycle);
        if (durationMinutes < 1 || durationMinutes > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException("A show must run between 1 and "
                    + MAX_DURATION_MINUTES + " minutes: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String getKind() {
        return "Show";
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    protected String describeExtra() {
        return ", duration=" + durationMinutes + " min";
    }
}
