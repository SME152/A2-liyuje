/**
 * A ride: the kind of attraction that has to pass a safety inspection before it
 * may carry visitors again.
 *
 * <p>The ride owns nothing about queues or cycles that it did not inherit; it
 * adds the one capability that separates it from a show, which is being
 * inspectable. The inspection state itself lives in an
 * {@link InspectionRegister} so {@link Toilet} can have exactly the same
 * behaviour without sharing a parent class with a ride.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private final InspectionRegister inspection;

    public Ride(String id, String name, int seatsPerCycle) {
        super(id, name, seatsPerCycle);
        this.inspection = new InspectionRegister(id, name);
    }

    @Override
    public String getKind() {
        return "Ride";
    }

    // The Inspectable contract is satisfied by forwarding to the register.

    @Override
    public String getInspectableId() {
        return getId();
    }

    @Override
    public String getInspectableName() {
        return getName();
    }

    @Override
    public void beginInspection(Staff inspector) {
        inspection.begin(inspector);
    }

    @Override
    public InspectionRecord completeInspection(Staff inspector, String outcome) {
        return inspection.complete(inspector, outcome);
    }

    @Override
    public boolean isUnderInspection() {
        return inspection.isUnderInspection();
    }

    @Override
    public String getInspectionStatus() {
        return inspection.status();
    }

    /** A ride that is being inspected is closed and must not run. */
    public boolean isOpenForUse() {
        return !isUnderInspection();
    }

    public InspectionRegister getInspectionRegister() {
        return inspection;
    }

    /**
     * A ride only runs when it is in a position to carry people safely: somebody
     * is operating it, it is not closed for a check, and at least one visitor is
     * waiting. Anything else is a refusal, not a cycle.
     */
    @Override
    protected String refusalReason() {
        if (!hasOperator()) {
            return "no operator is assigned";
        }
        if (isUnderInspection()) {
            return "it is closed for inspection";
        }
        if (isWaitingLineEmpty()) {
            return "nobody is waiting";
        }
        return null;
    }

    @Override
    protected String describeExtra() {
        return ", inspection=" + getInspectionStatus();
    }
}
