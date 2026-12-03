import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The inspection state and inspection history of one item.
 *
 * <p>A ride and a toilet have nothing else in common, so instead of duplicating
 * "am I closed right now?" and "what did the last check say?" in both classes,
 * each of them owns one of these and forwards to it. Composition keeps the
 * shared behaviour in a single place while the two classes stay unrelated.</p>
 */
public class InspectionRegister {

    private final String itemId;
    private final String itemName;
    private final List<InspectionRecord> records = new ArrayList<>();

    /** The inspector currently on the item, or null when nobody is checking. */
    private Staff inspector;

    public InspectionRegister(String itemId, String itemName) {
        this.itemId = itemId;
        this.itemName = itemName;
    }

    /** Closes the item and notes who is checking it. */
    public void begin(Staff inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs an inspector");
        }
        if (this.inspector != null) {
            throw new IllegalStateException(itemName + " is already being inspected by "
                    + this.inspector.shortLabel());
        }
        this.inspector = inspector;
        System.out.println("  " + label() + " is now CLOSED while " + inspector.shortLabel()
                + " carries out the inspection.");
    }

    /** Writes down the result, reopens the item and returns the new record. */
    public InspectionRecord complete(Staff inspector, String outcome) {
        if (this.inspector == null) {
            throw new IllegalStateException(itemName + " is not currently being inspected");
        }
        InspectionRecord record = new InspectionRecord(itemId, itemName, inspector, outcome);
        records.add(record);
        this.inspector = null;
        System.out.println("  " + label() + " inspection recorded: " + record.getOutcome()
                + ". It is open again.");
        return record;
    }

    public boolean isUnderInspection() {
        return inspector != null;
    }

    public Staff getInspector() {
        return inspector;
    }

    public int getInspectionCount() {
        return records.size();
    }

    /** Returns a copy so callers cannot rewrite the inspection history. */
    public List<InspectionRecord> getRecords() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }

    /** The most recent record, or null if the item has never been checked. */
    public InspectionRecord getLastRecord() {
        if (records.isEmpty()) {
            return null;
        }
        return records.get(records.size() - 1);
    }

    /** Readable state used by the item's own status line. */
    public String status() {
        if (inspector != null) {
            return "closed for inspection by " + inspector.shortLabel();
        }
        InspectionRecord last = getLastRecord();
        if (last == null) {
            return "open, never inspected";
        }
        return "open, last inspection: " + last.getOutcome();
    }

    private String label() {
        return itemName + " (" + itemId + ")";
    }
}
