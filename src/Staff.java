/**
 * A person employed by the park.
 *
 * <p>A staff member has a role on top of the details inherited from
 * {@link Person}. Two roles matter for this system: the operator who has to be
 * assigned before an attraction can run, and the inspector who carries out the
 * safety checks. For now the role is a short label; the work itself belongs to
 * the attractions and facilities the member is asked to handle.</p>
 */
public class Staff extends Person {

    public static final String ROLE_OPERATOR = "Attraction operator";
    public static final String ROLE_INSPECTOR = "Safety inspector";
    public static final String ROLE_MAINTENANCE = "Maintenance";

    private String role;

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

    @Override
    protected String describe() {
        return super.describe() + ", role=" + role;
    }

    @Override
    public String toString() {
        return "Staff[" + describe() + "]";
    }
}
