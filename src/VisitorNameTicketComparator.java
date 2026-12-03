import java.util.Comparator;

/**
 * Orders visitors by name, and settles visitors who share a name by ticket
 * type.
 *
 * <p>The visit history has to be shown in a second order that is independent of
 * age. Name plus ticket type gives such an order: it never looks at age at all.
 * The id is the final tie-breaker so two visitors with the same name and the
 * same ticket still appear in a predictable order, which keeps the console
 * output stable between runs.</p>
 */
public class VisitorNameTicketComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        if (first == second) {
            return 0;
        }
        if (first == null || second == null) {
            throw new NullPointerException("Cannot compare a null visitor");
        }
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byTicket = first.getTicketType().compareToIgnoreCase(second.getTicketType());
        if (byTicket != 0) {
            return byTicket;
        }
        return first.getId().compareTo(second.getId());
    }
}
