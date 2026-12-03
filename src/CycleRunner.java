import java.util.concurrent.Callable;

/**
 * Runs a number of cycles of one attraction on a worker thread.
 *
 * <p>This is the unit of work the park hands to its thread pool: one task per
 * attraction, so no two threads ever touch the same attraction's queue or visit
 * history. The only state shared between tasks is the park's
 * {@link ServedCounter}, and that is built to be updated from several threads at
 * once. Keeping the boundary here is what makes the whole run safe without
 * locking the model.</p>
 */
public class CycleRunner implements Callable<Integer> {

    private final Attraction attraction;
    private final int cycles;

    public CycleRunner(Attraction attraction, int cycles) {
        if (attraction == null) {
            throw new IllegalArgumentException("A cycle runner needs an attraction");
        }
        if (cycles < 1) {
            throw new IllegalArgumentException("A cycle runner needs at least one cycle");
        }
        this.attraction = attraction;
        this.cycles = cycles;
    }

    /**
     * Runs the cycles and reports how many seats they served.
     *
     * @return seats served by this attraction
     */
    @Override
    public Integer call() {
        int served = 0;
        for (int cycle = 0; cycle < cycles; cycle++) {
            served += attraction.runCycle();
        }
        return served;
    }
}
