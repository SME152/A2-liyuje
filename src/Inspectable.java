/**
 * Anything a staff member can inspect for safety before it is used again.
 *
 * <p>Rides need an inspection, shows do not, and a toilet needs one even though
 * it is not an attraction at all. That mix is exactly why this is an interface
 * and not a superclass: it lets unrelated types share one capability without
 * forcing them into a family tree that would make no sense. A future car park
 * or first aid station can be inspected by implementing this contract and
 * nothing else.</p>
 *
 * <p>The contract deliberately stops at inspection. Queues, operators and
 * "running a cycle" belong to attractions and must not leak in here, because a
 * toilet honours the same contract as a ride.</p>
 */
public interface Inspectable {

    /** Identifier of the item being inspected, numeric like every other id. */
    String getInspectableId();

    /** Name shown to staff on the inspection sheet and in log lines. */
    String getInspectableName();

    /**
     * Closes the item so it cannot be used while the check is under way.
     * Called by {@link Staff#performInspection(Inspectable, String)}.
     *
     * @param inspector the staff member carrying out the check
     * @throws IllegalStateException if an inspection is already running
     */
    void beginInspection(Staff inspector);

    /**
     * Records the result and reopens the item.
     *
     * @param inspector the staff member who carried out the check
     * @param outcome   what the inspection found
     * @return the record that was added to the item's inspection history
     */
    InspectionRecord completeInspection(Staff inspector, String outcome);

    /** True while a check is under way and the item is closed. */
    boolean isUnderInspection();

    /** Short readable description of the current inspection state. */
    String getInspectionStatus();
}
