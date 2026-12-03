import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * The line of visitors waiting for one attraction.
 *
 * <p>Visitors are served strictly in the order they arrived and there is no cap
 * on how many may wait, so the underlying structure is a {@link Deque} used as
 * a first in, first out queue. {@code ArrayDeque} is the natural pick: adding to
 * the tail and taking from the head are both constant time, no element is ever
 * shifted around the way an {@code ArrayList} would have to shift when the
 * front is removed, and unlike {@code LinkedList} it does not allocate a node
 * per visitor. A sorted structure would be wrong here because the fair order is
 * arrival order, not age or name.</p>
 *
 * <p>The class prints every change it makes, because the console is the only
 * way to see the queue moving.</p>
 */
public class WaitingLine {

    private final String ownerLabel;
    private final Deque<Visitor> line = new ArrayDeque<>();

    /** @param ownerLabel name and id of the attraction this line belongs to */
    public WaitingLine(String ownerLabel) {
        if (ownerLabel == null || ownerLabel.trim().isEmpty()) {
            throw new IllegalArgumentException("A waiting line needs an owner");
        }
        this.ownerLabel = ownerLabel;
    }

    /**
     * Adds a visitor to the back of the line.
     *
     * @return the position the visitor now holds, counting from one
     */
    public int join(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot add a null visitor to a waiting line");
        }
        line.addLast(visitor);
        int nowWaiting = line.size();
        System.out.println("  " + visitor.getName() + " (" + visitor.getId() + ") joined the line at "
                + ownerLabel + ". There " + (nowWaiting == 1 ? "is now 1 visitor" : "are now " + nowWaiting + " visitors")
                + " waiting.");
        return nowWaiting;
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor, or null when nobody is waiting
     */
    public Visitor removeNext() {
        Visitor next = line.pollFirst();
        if (next == null) {
            System.out.println("  Nobody is waiting at " + ownerLabel + ", so there is no next visitor.");
        } else {
            System.out.println("  Next to be served at " + ownerLabel + ": "
                    + next.getName() + " (" + next.getId() + ").");
        }
        return next;
    }

    /**
     * Takes up to {@code maxVisitors} visitors from the front, for one cycle of
     * an attraction. The caller narrates the cycle as a whole, so this method
     * stays quiet and simply hands the batch over.
     */
    public List<Visitor> takeUpTo(int maxVisitors) {
        List<Visitor> batch = new ArrayList<>();
        if (maxVisitors <= 0) {
            return batch;
        }
        while (batch.size() < maxVisitors && !line.isEmpty()) {
            batch.add(line.pollFirst());
        }
        return batch;
    }

    public int size() {
        return line.size();
    }

    public boolean isEmpty() {
        return line.isEmpty();
    }

    /** Prints the line in the order the visitors will be served. */
    public void display() {
        if (line.isEmpty()) {
            System.out.println("  The line at " + ownerLabel + " is empty.");
            return;
        }
        System.out.println("  Line at " + ownerLabel + " (" + line.size() + " waiting, front first):");
        int position = 1;
        for (Visitor visitor : line) {
            System.out.println("    " + position + ". " + visitor.getName()
                    + " (" + visitor.getId() + ", age " + visitor.getAge() + ")");
            position++;
        }
    }

    /** A copy of the queue in service order, for display and for saving. */
    public List<Visitor> snapshot() {
        return new ArrayList<>(line);
    }
}
