import java.util.concurrent.atomic.AtomicInteger;

/**
 * A single tally of seats served that every attraction in the park adds to.
 *
 * <p>Several attractions run at the same time, so this number is written from
 * more than one thread. A plain {@code int} would be wrong here: {@code count++}
 * is read, add, write, and two threads doing that at once can both read the same
 * value, so one of the two increases is lost and the final total is too small.
 * {@link AtomicInteger} performs the add as one indivisible operation, which is
 * the smallest change that makes the shared total always correct.</p>
 *
 * <p>The tally counts seats served since this counter was created, so it agrees
 * with the sum of the attractions' visit histories while the park runs. Loading
 * a saved park rebuilds the histories but starts a new tally.</p>
 */
public class ServedCounter {

    private final AtomicInteger seatsServed = new AtomicInteger();

    /** Adds the seats one cycle served. Zero and negative values are ignored. */
    public void add(int seats) {
        if (seats > 0) {
            seatsServed.addAndGet(seats);
        }
    }

    public int total() {
        return seatsServed.get();
    }

    public void reset() {
        seatsServed.set(0);
    }
}
