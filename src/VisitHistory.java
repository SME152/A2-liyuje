import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The record of who an attraction has served.
 *
 * <p>The history grows all day with no known size up front, so it is backed by
 * an {@code ArrayList}: appending is constant time and the whole list is walked
 * from index 0 when it is displayed, which is the access pattern used here. The
 * same visitor may appear more than once, because somebody who rides three
 * times did sit through three cycles, so this collection must not enforce
 * uniqueness.</p>
 *
 * <p>Displaying it in a second order never touches the stored order: a copy is
 * sorted and printed, so the history stays in service order underneath.</p>
 */
public class VisitHistory {

    private final String ownerLabel;
    private final List<Visitor> served = new ArrayList<>();

    /** @param ownerLabel name and id of the attraction this history belongs to */
    public VisitHistory(String ownerLabel) {
        this.ownerLabel = ownerLabel;
    }

    /** Appends one served visitor to the history. */
    public void record(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot record a null visitor");
        }
        served.add(visitor);
        System.out.println("  Recorded " + visitor.getName() + " (" + visitor.getId()
                + ") in the visit history of " + ownerLabel + ".");
    }

    /**
     * Asks whether this visitor already appears in the history. The comparison
     * uses {@code Person.equals}, so a different object with the same id counts
     * as the same person.
     */
    public boolean contains(Visitor visitor) {
        return served.contains(visitor);
    }

    /** Number of visits, so a repeat visitor counts once per visit. */
    public int size() {
        return served.size();
    }

    /** Number of different people in the history, repeat visitors counted once. */
    public int distinctVisitorCount() {
        return new HashSet<>(served).size();
    }

    /**
     * Reports the number of visits on the console. The reporting methods are
     * separate from the plain queries above so that printing an attraction's
     * summary line never writes to the console by accident.
     */
    public int reportVisitCount() {
        int total = served.size();
        System.out.println("  Visit history of " + ownerLabel + " holds " + total
                + (total == 1 ? " visit." : " visits."));
        return total;
    }

    /** Reports how many different people the history holds. */
    public int reportDistinctVisitorCount() {
        int people = distinctVisitorCount();
        System.out.println("  Visit history of " + ownerLabel + " was reached by "
                + people + " different visitors.");
        return people;
    }

    /** Reports whether one visitor already appears, on the console. */
    public boolean reportContains(Visitor visitor) {
        boolean found = contains(visitor);
        System.out.println("  Visit history of " + ownerLabel + " contains "
                + (visitor == null ? "null" : visitor.getName() + " (" + visitor.getId() + ")")
                + ": " + found);
        return found;
    }

    /** Prints the history in the order the visitors were served. */
    public void displayAll() {
        System.out.println("  Visit history of " + ownerLabel + " in service order:");
        printNumbered(served);
    }

    /** Prints the history youngest visitor first, using the natural ordering. */
    public void displayByAge() {
        List<Visitor> ordered = new ArrayList<>(served);
        Collections.sort(ordered);
        System.out.println("  Visit history of " + ownerLabel + " ordered by age:");
        printNumbered(ordered);
    }

    /** Prints the history ordered by name, then ticket type. */
    public void displayByNameThenTicket() {
        List<Visitor> ordered = new ArrayList<>(served);
        Collections.sort(ordered, new VisitorNameTicketComparator());
        System.out.println("  Visit history of " + ownerLabel + " ordered by name, then ticket type:");
        printNumbered(ordered);
    }

    /** A copy of the history in service order, for saving and for display. */
    public List<Visitor> snapshot() {
        return new ArrayList<>(served);
    }

    private void printNumbered(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("    (nothing here yet)");
            return;
        }
        for (int i = 0; i < visitors.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + visitors.get(i));
        }
    }
}
