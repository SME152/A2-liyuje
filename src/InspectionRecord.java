import java.time.LocalTime;

/**
 * One completed safety check: who inspected what, when, and what they found.
 *
 * <p>The record is immutable. Once an inspection is written down nobody can
 * adjust its outcome afterwards, which is the point of keeping a record at
 * all.</p>
 */
public class InspectionRecord {

    private final String itemId;
    private final String itemName;
    private final String inspectorId;
    private final String inspectorName;
    private final String outcome;
    private final LocalTime completedAt;

    public InspectionRecord(String itemId, String itemName, Staff inspector, String outcome) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs an inspector");
        }
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection needs an outcome");
        }
        this.itemId = itemId;
        this.itemName = itemName;
        this.inspectorId = inspector.getId();
        this.inspectorName = inspector.getName();
        this.outcome = outcome.trim();
        this.completedAt = LocalTime.now().withNano(0);
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public String getInspectorId() {
        return inspectorId;
    }

    public String getOutcome() {
        return outcome;
    }

    public LocalTime getCompletedAt() {
        return completedAt;
    }

    /** A single line suitable for the console and for the inspection history. */
    @Override
    public String toString() {
        return "Inspection[" + completedAt + " " + itemName + " (" + itemId + ") by "
                + inspectorName + " (" + inspectorId + "): " + outcome + "]";
    }
}
