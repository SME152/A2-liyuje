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

    /**
     * A show needs somebody operating it, but it goes ahead even when nobody is
     * waiting: performers on a stage play to an empty house and the cycle still
     * counts. This is the whole difference between a show and a ride, and it is
     * three lines long because everything else is inherited.
     */
    @Override
    protected String refusalReason() {
        if (!hasOperator()) {
            return "no operator is assigned";
        }
        return null;
    }

    @Override
    protected String describeExtra() {
        return ", duration=" + durationMinutes + " min";
    }
}
