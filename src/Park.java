import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * The whole park: every attraction in it, plus everybody who came through the
 * gate.
 *
 * <p>Attractions are held in a {@code LinkedHashMap} keyed by their identifier.
 * That gives a direct one-step lookup for management ("find attraction 702")
 * instead of walking a list and comparing ids, and because it is the linked
 * variant the attractions still come back in the order they were registered,
 * which keeps the printed report stable.</p>
 *
 * <p>People, on the other hand, must not be counted twice no matter how often
 * they arrive or which attractions they visit, so they live in a
 * {@code HashSet}. That set leans on {@code Person.equals}/{@code hashCode}: two
 * objects with the same visitor id are one person to the set, which is exactly
 * the rule the park needs.</p>
 */
public class Park {

    private final String name;

    /** Attraction by id, in registration order. */
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    /** Everybody admitted through the gate, one entry per person. */
    private final Set<Visitor> admittedVisitors = new HashSet<>();

    /** One shared tally that every attraction in this park adds its seats to. */
    private final ServedCounter servedCounter = new ServedCounter();

    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A park needs a name");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    /**
     * Adds an attraction to the park.
     *
     * @throws IllegalArgumentException if an attraction with that id is already
     *                                  registered, which keeps identifiers unique
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Cannot register a null attraction");
        }
        Attraction existing = attractions.get(attraction.getId());
        if (existing != null) {
            throw new IllegalArgumentException("Attraction id " + attraction.getId()
                    + " is already used by " + existing.getName());
        }
        attractions.put(attraction.getId(), attraction);
        // From now on every seat this attraction serves is counted once in the
        // park-wide tally, which is safe to update from several threads.
        attraction.attachCounter(servedCounter);
        System.out.println("  Registered " + attraction.getKind().toLowerCase() + " "
                + attraction.label() + " with " + attraction.getSeatsPerCycle()
                + (attraction.getSeatsPerCycle() == 1 ? " seat" : " seats") + " per cycle.");
    }

    /**
     * Looks an attraction up by its identifier.
     *
     * @return the attraction, or null when no attraction carries that id
     */
    public Attraction findAttraction(String id) {
        Attraction found = attractionById(id);
        if (found == null) {
            System.out.println("  Looked up attraction " + id + ": no attraction with that id.");
        } else {
            System.out.println("  Looked up attraction " + id + ": " + found.getKind() + " "
                    + found.label() + ", " + found.getVisitCount()
                    + (found.getVisitCount() == 1 ? " seat" : " seats") + " served so far.");
        }
        return found;
    }

    /**
     * The quiet form of the lookup, for code that asks often and does its own
     * reporting, such as the storage layer rebuilding the park.
     */
    Attraction attractionById(String id) {
        if (id == null) {
            return null;
        }
        return attractions.get(id.trim());
    }

    /** True when an attraction with this id is registered. */
    public boolean hasAttraction(String id) {
        return attractions.containsKey(id);
    }

    public int getAttractionCount() {
        return attractions.size();
    }

    /** The registered attractions in registration order. */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Records that a visitor came through the gate. A second object for the same
     * person is accepted but changes nothing, because the set already holds that
     * person.
     */
    public void admit(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot admit a null visitor");
        }
        if (admittedVisitors.add(visitor)) {
            System.out.println("  Admitted " + visitor.getName() + " (" + visitor.getId()
                    + "). " + admittedVisitors.size() + " different "
                    + (admittedVisitors.size() == 1 ? "visitor" : "visitors") + " so far.");
        } else {
            System.out.println("  " + visitor.getName() + " (" + visitor.getId()
                    + ") is already inside the park, so the count stays at "
                    + admittedVisitors.size() + ".");
        }
    }

    /** How many different people the gate has let in today. */
    public int getAdmittedVisitorCount() {
        return admittedVisitors.size();
    }

    /**
     * How many different people the attractions have actually served, counting a
     * visitor once even if they saw three different attractions.
     */
    public int getDistinctServedVisitorCount() {
        Set<Visitor> served = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            served.addAll(attraction.getServedVisitors());
        }
        return served.size();
    }

    /** Total seats handed out across every attraction, repeats included. */
    public int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getVisitCount();
        }
        return total;
    }

    /** Prints every registered attraction with its current numbers. */
    public void displayAttractions() {
        System.out.println("  " + name + " has " + attractions.size() + " attractions registered:");
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction);
        }
    }

    /**
     * Prints the management report: seats served per attraction, the park-wide
     * total, and how many different people those seats belong to.
     */
    public void displayServedReport() {
        System.out.println("  Seats served at each attraction:");
        for (Attraction attraction : attractions.values()) {
            System.out.println("    " + attraction.label() + ": "
                    + attraction.getVisitCount() + " seats, "
                    + attraction.getDistinctVisitorCount() + " different visitors, "
                    + attraction.getCyclesCompleted()
                    + (attraction.getCyclesCompleted() == 1 ? " cycle" : " cycles"));
        }
        System.out.println("  Park-wide seats served: " + getTotalSeatsServed());
        System.out.println("  Park-wide distinct visitors served: " + getDistinctServedVisitorCount());
        System.out.println("  Visitors admitted at the gate: " + getAdmittedVisitorCount());
    }

    /** Total seats served, as counted by the shared tally while attractions run. */
    public int getServedCounterTotal() {
        return servedCounter.total();
    }

    /**
     * Runs every attraction at the same time instead of one after another.
     *
     * <p>A fixed thread pool is handed one {@link CycleRunner} task per
     * attraction. {@code invokeAll} starts them, waits until every one of them
     * has finished, and returns their results in the same order, so the park does
     * not have to start threads by hand or count finished ones itself. Each task
     * owns one attraction, and the only shared variable they touch is the
     * {@link ServedCounter}, which is thread safe.</p>
     *
     * @param cyclesPerAttraction how many cycles each attraction should run
     * @return seats served by the whole park during this run
     */
    public int runAllConcurrently(int cyclesPerAttraction) {
        if (cyclesPerAttraction < 1) {
            throw new IllegalArgumentException("An attraction needs at least one cycle to run");
        }
        List<Attraction> running = getAttractions();
        if (running.isEmpty()) {
            System.out.println("  There are no attractions to run.");
            return 0;
        }
        System.out.println("  " + running.size() + " attractions start running in parallel, "
                + cyclesPerAttraction + (cyclesPerAttraction == 1 ? " cycle" : " cycles") + " each.");

        List<Callable<Integer>> tasks = new ArrayList<>();
        for (Attraction attraction : running) {
            tasks.add(new CycleRunner(attraction, cyclesPerAttraction));
        }

        ExecutorService pool = Executors.newFixedThreadPool(running.size());
        int served = 0;
        try {
            List<Future<Integer>> results = pool.invokeAll(tasks);
            for (Future<Integer> result : results) {
                served += result.get();
            }
        } catch (InterruptedException e) {
            // Somebody asked the program to stop: note it and let the caller see
            // the partial total rather than pretending everything finished.
            Thread.currentThread().interrupt();
            System.out.println("  The concurrent run was interrupted before every attraction finished.");
        } catch (ExecutionException e) {
            System.out.println("  An attraction failed while it was running: " + e.getCause());
        } finally {
            pool.shutdown();
        }

        System.out.println("  Every attraction has finished. Seats served during this run: " + served);
        return served;
    }

    @Override
    public String toString() {
        return "Park[" + name + ", attractions=" + attractions.size()
                + ", admitted=" + admittedVisitors.size() + "]";
    }
}
