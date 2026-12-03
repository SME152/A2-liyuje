/**
 * A toilet block: a facility, not an attraction.
 *
 * <p>The brief is explicit that a toilet is not an attraction, yet staff must be
 * able to inspect it and close it while they do. It therefore implements
 * {@link Inspectable} directly and shares no parent class with {@link Ride},
 * which is the whole point of using an interface for this capability.</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private final boolean accessible;
    private final InspectionRegister inspection;

    /**
     * @param id         numeric identifier, unique across the park
     * @param name       the name on the park map
     * @param accessible whether the block has an accessible cubicle
     */
    public Toilet(String id, String name, boolean accessible) {
        this.id = Ids.requireNumeric("Toilet id", id);
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet name is required");
        }
        this.name = name.trim();
        this.accessible = accessible;
        this.inspection = new InspectionRegister(this.id, this.name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAccessible() {
        return accessible;
    }

    @Override
    public String getInspectableId() {
        return id;
    }

    @Override
    public String getInspectableName() {
        return name;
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

    /** A block that is being inspected is closed to visitors until it reopens. */
    public boolean isOpenForUse() {
        return !inspection.isUnderInspection();
    }

    public InspectionRegister getInspectionRegister() {
        return inspection;
    }

    @Override
    public String toString() {
        return "Toilet[" + name + " (" + id + "), accessible=" + accessible
                + ", status=" + getInspectionStatus() + "]";
    }
}
