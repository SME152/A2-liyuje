import java.util.List;

/**
 * The part of the park that visitors queue for and are served by.
 *
 * <p>Everything an attraction of any kind needs lives here once: the identifier,
 * the name, how many visitors one cycle serves, the waiting line, the visit
 * history and the operator who is currently running it. {@link Ride} and
 * {@link Show} add only what makes them different.</p>
 *
 * <p>The class is abstract because a plain "attraction" is not a thing the park
 * can build. It would have no answer to what running a cycle means for it, and
 * that answer is exactly what the subclasses supply later.</p>
 *
 * <p>The identifier is final and set in the constructor, so an attraction's
 * identity can never drift. Uniqueness is enforced where attractions are
 * collected, in {@code Park.register}, which refuses an id that is already
 * taken.</p>
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    private final int seatsPerCycle;
    private final WaitingLine waitingLine;
    private final VisitHistory visitHistory;

    private Staff operator;
    private int cyclesCompleted;

    /** Set when a cycle is refused, so the reason can be shown afterwards. */
    private String lastRefusalReason;

    /** The park's shared tally, attached when this attraction is registered. */
    private ServedCounter servedCounter;

    /**
     * @param id            numeric identifier, unique across the park
     * @param name          the name visitors know the attraction by
     * @param seatsPerCycle how many visitors one cycle can serve
     */
    protected Attraction(String id, String name, int seatsPerCycle) {
        this.id = checkId(id);
        this.name = checkName(name);
        if (seatsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle");
        }
        this.seatsPerCycle = seatsPerCycle;
        String label = name + " (" + id + ")";
        this.waitingLine = new WaitingLine(label);
        this.visitHistory = new VisitHistory(label);
    }

    private static String checkId(String id) {
        return Ids.requireNumeric("Attraction id", id);
    }

    private static String checkName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name is required");
        }
        return name.trim();
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    public final int getCyclesCompleted() {
        return cyclesCompleted;
    }

    /** Used by the subclasses when one of their cycles finishes. */
    protected final void countCycle() {
        cyclesCompleted++;
    }

    /**
     * Puts the cycle count back when a saved park is loaded.
     *
     * <p>Package private on purpose: the number is otherwise only ever moved by
     * running a cycle, so nothing outside the storage layer should be able to
     * rewrite it. A negative count from a damaged file is refused.</p>
     */
    void restoreCycleCount(int cycles) {
        if (cycles < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative: " + cycles);
        }
        this.cyclesCompleted = cycles;
    }

    /**
     * Hands the attraction the park's shared tally, so every seat it serves is
     * counted once for the whole park. Called when the attraction is registered
     * and left null for an attraction that belongs to no park.
     */
    void attachCounter(ServedCounter counter) {
        this.servedCounter = counter;
    }

    /** "Ride" or "Show"; used in log lines and when saving the park. */
    public abstract String getKind();

    /**
     * The rule for this kind of attraction: what, if anything, stops a cycle
     * from running right now.
     *
     * @return the reason a cycle cannot run, or null when it can
     */
    protected abstract String refusalReason();

    /**
     * Runs one cycle: everyone at the front of the line up to the number of
     * seats comes off the line, every one of them goes into the visit history,
     * and the cycle is counted.
     *
     * <p>The shared half of the work lives here once. What the subclasses supply
     * is the only thing that actually differs, which is the rule for whether a
     * cycle may start: a ride needs somebody waiting, a show performs whether or
     * not the house is full. The method is final so no subclass can skip
     * recording the visitors it served.</p>
     *
     * @return how many visitors were served by this cycle
     */
    public final int runCycle() {
        String refusal = refusalReason();
        if (refusal != null) {
            lastRefusalReason = refusal;
            System.out.println("  " + label() + " did not run: " + refusal + ".");
            return 0;
        }
        lastRefusalReason = null;
        List<Visitor> batch = takeNextVisitors(seatsPerCycle);
        countCycle();
        if (servedCounter != null) {
            servedCounter.add(batch.size());
        }
        System.out.println("  " + label() + " starts cycle " + cyclesCompleted + " with "
                + batch.size() + (batch.size() == 1 ? " visitor" : " visitors") + " from the line.");
        for (Visitor visitor : batch) {
            recordVisit(visitor);
        }
        if (batch.isEmpty()) {
            System.out.println("  " + label() + " finished cycle " + cyclesCompleted
                    + " with nobody to serve, and it still counts as a cycle.");
        } else {
            System.out.println("  " + label() + " finished cycle " + cyclesCompleted + " with "
                    + batch.size() + " served and " + getWaitingLineSize() + " still waiting.");
        }
        return batch.size();
    }

    /** Why the most recent cycle was refused, or null if it ran. */
    public String getLastRefusalReason() {
        return lastRefusalReason;
    }

    /** Name and id in one string, for log lines. */
    public final String label() {
        return name + " (" + id + ")";
    }

    // -----------------------------------------------------------------
    // The operator
    // -----------------------------------------------------------------

    /**
     * Assigns the staff member who will run this attraction. Assigning somebody
     * new replaces the previous operator rather than adding a second one.
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Cannot assign a null operator");
        }
        if (operator != null) {
            System.out.println("  " + operator.shortLabel() + " hands over " + label() + " to "
                    + staff.shortLabel() + ".");
        } else {
            System.out.println("  " + staff.shortLabel() + " is now operating " + label() + ".");
        }
        this.operator = staff;
    }

    /** Removes the operator, which leaves the attraction unable to run cycles. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("  " + label() + " has no operator to remove.");
            return;
        }
        System.out.println("  " + operator.shortLabel() + " has been removed from " + label() + ".");
        this.operator = null;
    }

    public Staff getOperator() {
        return operator;
    }

    public boolean hasOperator() {
        return operator != null;
    }

    // -----------------------------------------------------------------
    // The waiting line
    // -----------------------------------------------------------------

    /** Adds a visitor to the back of this attraction's line. */
    public void joinLine(Visitor visitor) {
        waitingLine.join(visitor);
    }

    /** Removes and returns the visitor at the front of the line. */
    public Visitor removeNextVisitor() {
        return waitingLine.removeNext();
    }

    /** Prints the line in service order. */
    public void displayWaitingLine() {
        waitingLine.display();
    }

    public int getWaitingLineSize() {
        return waitingLine.size();
    }

    public boolean isWaitingLineEmpty() {
        return waitingLine.isEmpty();
    }

    /** The waiting visitors in service order, for saving and for display. */
    public List<Visitor> getWaitingVisitors() {
        return waitingLine.snapshot();
    }

    // -----------------------------------------------------------------
    // The visit history
    // -----------------------------------------------------------------

    /** Prints the served visitors in the order they were served. */
    public void displayVisitHistory() {
        visitHistory.displayAll();
    }

    /** Prints the served visitors youngest first. */
    public void displayVisitHistoryByAge() {
        visitHistory.displayByAge();
    }

    /** Prints the served visitors ordered by name and then ticket type. */
    public void displayVisitHistoryByNameThenTicket() {
        visitHistory.displayByNameThenTicket();
    }

    /** Number of visits, so a repeat visitor counts once per visit. */
    public int getVisitCount() {
        return visitHistory.size();
    }

    /** Number of different visitors this attraction has served. */
    public int getDistinctVisitorCount() {
        return visitHistory.distinctVisitorCount();
    }

    public boolean hasServed(Visitor visitor) {
        return visitHistory.contains(visitor);
    }

    /** Reports the number of visits on the console. */
    public void reportVisitCount() {
        visitHistory.reportVisitCount();
    }

    /** Reports how many different visitors the attraction has served. */
    public void reportDistinctVisitorCount() {
        visitHistory.reportDistinctVisitorCount();
    }

    /** Reports whether one visitor appears in the history. */
    public boolean reportHasServed(Visitor visitor) {
        return visitHistory.reportContains(visitor);
    }

    /** The served visitors in service order, for saving and for display. */
    public List<Visitor> getServedVisitors() {
        return visitHistory.snapshot();
    }

    /** Access for subclasses that need to hand a batch of visitors to the history. */
    protected final void recordServedVisitor(Visitor visitor) {
        visitHistory.record(visitor);
    }

    /**
     * Writes one served visitor into the history. A cycle calls this for every
     * visitor it carries, and a repeat visitor is recorded again on purpose.
     */
    public void recordVisit(Visitor visitor) {
        visitHistory.record(visitor);
    }

    /** Access for subclasses that need to fill a cycle from the line. */
    protected final List<Visitor> takeNextVisitors(int seats) {
        return waitingLine.takeUpTo(seats);
    }

    @Override
    public String toString() {
        return getKind() + "[" + label() + ", seats per cycle=" + seatsPerCycle
                + ", waiting=" + waitingLine.size() + ", served=" + visitHistory.size()
                + ", cycles=" + cyclesCompleted
                + ", operator=" + (operator == null ? "none" : operator.shortLabel())
                + describeExtra() + "]";
    }

    /**
     * Lets a subclass add its own details to {@link #toString()}. Rides append
     * their inspection state; shows have nothing extra to say here.
     */
    protected String describeExtra() {
        return "";
    }
}
