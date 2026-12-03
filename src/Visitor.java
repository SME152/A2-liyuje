/**
 * A person who has come to the park and queues for its attractions.
 *
 * <p>On top of the details inherited from {@link Person}, a visitor carries a
 * ticket type. Two {@code Visitor} objects that share an id are the same
 * person: that is decided once in {@code Person.equals} and inherited here, so
 * the visit history and the park-wide visitor set agree on what "already seen
 * this visitor" means.</p>
 *
 * <p>Age ordering is inherited from {@link Person#compareTo(Person)}; the
 * visitor class needs no duplicate code for it.</p>
 */
public class Visitor extends Person {

    /** Ticket types the gate sells on a normal day. */
    public static final String TICKET_DAY = "Day pass";
    public static final String TICKET_ANNUAL = "Annual pass";
    public static final String TICKET_GROUP = "Group pass";

    private String ticketType;

    /**
     * Most visitors buy a day pass, so that is the sensible default and the
     * caller only has to name a different ticket when there is one.
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, TICKET_DAY);
    }

    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        setTicketType(ticketType);
    }

    public String getTicketType() {
        return ticketType;
    }

    public final void setTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type is required");
        }
        this.ticketType = ticketType.trim();
    }

    @Override
    protected String describe() {
        return super.describe() + ", ticket=" + ticketType;
    }

    @Override
    public String toString() {
        return "Visitor[" + describe() + "]";
    }
}
