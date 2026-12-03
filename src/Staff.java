import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A person employed by the park.
 *
 * <p>A staff member has a role on top of the details inherited from
 * {@link Person}. Two roles matter for this system: the operator who has to be
 * assigned before an attraction can run, and the inspector who carries out the
 * safety checks.</p>
 *
 * <p>Inspecting is the one piece of behaviour that belongs on the staff member
 * rather than on the thing being inspected, so the method here takes any
 * {@link Inspectable} and the park can pass it a ride or a toilet without
 * knowing which one it holds.</p>
 */
public class Staff extends Person {

    public static final String ROLE_OPERATOR = "Attraction operator";
    public static final String ROLE_INSPECTOR = "Safety inspector";
    public static final String ROLE_MAINTENANCE = "Maintenance";

    private String role;

    /** Every inspection this member has carried out during the day. */
    private final List<InspectionRecord> inspectionsPerformed = new ArrayList<>();

    /** Defaults to an attraction operator, the park's most common role. */
    public Staff(String id, String name, int age) {
        this(id, name, age, ROLE_OPERATOR);
    }

    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        setRole(role);
    }

    public String getRole() {
        return role;
    }

    public final void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role is required");
        }
        this.role = role.trim();
    }

    /** A short label used in log lines, for example "Maya Chen (101)". */
    public String shortLabel() {
        return getName() + " (" + getId() + ")";
    }

    /**
     * Inspects anything that honours the {@link Inspectable} contract: closes
     * it, records what was found, and reopens it.
     *
     * @param item    the ride, toilet or other inspectable item
     * @param outcome what the check found
     * @return the record added to the item's inspection history
     */
    public InspectionRecord performInspection(Inspectable item, String outcome) {
        if (item == null) {
            throw new IllegalArgumentException("There is nothing to inspect");
        }
        System.out.println();
        System.out.println(shortLabel() + " starts an inspection of the "
                + item.getInspectableName() + " (" + item.getInspectableId() + ").");
        item.beginInspection(this);
        InspectionRecord record = item.completeInspection(this, outcome);
        inspectionsPerformed.add(record);
        return record;
    }

    /** The inspections this member has carried out, newest last. */
    public List<InspectionRecord> getInspectionsPerformed() {
        return Collections.unmodifiableList(new ArrayList<>(inspectionsPerformed));
    }

    @Override
    protected String describe() {
        return super.describe() + ", role=" + role;
    }

    @Override
    public String toString() {
        return "Staff[" + describe() + "]";
    }
}
