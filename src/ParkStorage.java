import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Saves the park to a text file and builds a working park back from it.
 *
 * <p>One record per line, fields separated by a vertical bar, and the first
 * field says what kind of record it is. A text file is easy to read in a text
 * editor when a restore goes wrong, which matters more than saving space for a
 * park of this size.</p>
 *
 * <p>Format:</p>
 * <pre>
 * # A2-liyuje theme park backup v1
 * PARK|Blue Harbour Park
 * STAFF|109|Kenji Watanabe|44|Attraction operator
 * VISITOR|911|Isaac Newman|23|Day pass
 * RIDE|901|Comet Coaster|2|109
 * SHOW|902|Water and Light Show|15|22|110
 * QUEUE|901|911
 * HISTORY|901|911
 * CYCLES|901|1
 * </pre>
 *
 * <p>Restoring is done in two passes over the same lines. The first pass builds
 * the staff, the visitors and the attractions; the second pass fills the queues,
 * the histories, the cycle counts and the operator links, because those records
 * refer to objects that have to exist first. Both passes skip a line they cannot
 * understand, report it, and carry on, so one damaged line does not cost the
 * rest of the park's data.</p>
 */
public final class ParkStorage {

    /** First line of every backup, used to recognise a file that is not ours. */
    private static final String FILE_HEADER = "# A2-liyuje theme park backup v1";

    private static final String SEPARATOR = "|";

    /** Utility class: never instantiated. */
    private ParkStorage() {
    }

    /**
     * Writes the park to a text file, creating its folder when needed.
     *
     * @param park the park to save
     * @param file where to write it
     * @throws ParkStorageException if the file cannot be written
     */
    public static void save(Park park, File file) throws ParkStorageException {
        if (park == null) {
            throw new IllegalArgumentException("There is no park to save");
        }
        if (file == null) {
            throw new IllegalArgumentException("There is no file to save to");
        }
        File folder = file.getParentFile();
        int records = 0;
        try {
            if (folder != null && !folder.exists()) {
                folder.mkdirs();
            }
            // try-with-resources closes the writer on every exit path, including
            // an exception half way through writing.
            try (PrintWriter writer = new PrintWriter(
                    new BufferedWriter(new FileWriter(file)))) {
                writer.println(FILE_HEADER);
                records++;

                writer.println("PARK" + SEPARATOR + park.getName());
                records++;

                // Everyone and everything an attraction refers to has to be
                // written before the records that point at them.
                Set<Staff> operators = new LinkedHashSet<>();
                Set<Visitor> people = new LinkedHashSet<>();
                for (Attraction attraction : park.getAttractions()) {
                    if (attraction.getOperator() != null) {
                        operators.add(attraction.getOperator());
                    }
                    people.addAll(attraction.getWaitingVisitors());
                    people.addAll(attraction.getServedVisitors());
                }
                for (Staff staff : operators) {
                    writer.println("STAFF" + SEPARATOR + staff.getId() + SEPARATOR + staff.getName()
                            + SEPARATOR + staff.getAge() + SEPARATOR + staff.getRole());
                    records++;
                }
                for (Visitor visitor : people) {
                    writer.println("VISITOR" + SEPARATOR + visitor.getId() + SEPARATOR
                            + visitor.getName() + SEPARATOR + visitor.getAge() + SEPARATOR
                            + visitor.getTicketType());
                    records++;
                }

                for (Attraction attraction : park.getAttractions()) {
                    String operatorId = attraction.getOperator() == null
                            ? "" : attraction.getOperator().getId();
                    if (attraction instanceof Show) {
                        Show show = (Show) attraction;
                        writer.println("SHOW" + SEPARATOR + show.getId() + SEPARATOR + show.getName()
                                + SEPARATOR + show.getSeatsPerCycle() + SEPARATOR
                                + show.getDurationMinutes() + SEPARATOR + operatorId);
                    } else {
                        writer.println("RIDE" + SEPARATOR + attraction.getId() + SEPARATOR
                                + attraction.getName() + SEPARATOR + attraction.getSeatsPerCycle()
                                + SEPARATOR + operatorId);
                    }
                    records++;
                }

                for (Attraction attraction : park.getAttractions()) {
                    for (Visitor visitor : attraction.getWaitingVisitors()) {
                        writer.println("QUEUE" + SEPARATOR + attraction.getId() + SEPARATOR
                                + visitor.getId());
                        records++;
                    }
                    for (Visitor visitor : attraction.getServedVisitors()) {
                        writer.println("HISTORY" + SEPARATOR + attraction.getId() + SEPARATOR
                                + visitor.getId());
                        records++;
                    }
                    writer.println("CYCLES" + SEPARATOR + attraction.getId() + SEPARATOR
                            + attraction.getCyclesCompleted());
                    records++;
                }

                writer.flush();
                // PrintWriter swallows IOExceptions, so the error flag is the
                // only way to notice a disk that filled up on the last line.
                if (writer.checkError()) {
                    throw new ParkStorageException("The backup file could not be written completely");
                }
            }
        } catch (IOException e) {
            throw new ParkStorageException("Could not save the park to " + file + ": " + e.getMessage(), e);
        }
        System.out.println("  Saved " + records + " records to " + file + ".");
    }

    /**
     * Reads a backup and builds a park from it.
     *
     * @param file the backup to read
     * @return a park holding everything that could be read
     * @throws ParkStorageException if the file is missing, unreadable or not a
     *                              backup at all
     */
    public static Park restore(File file) throws ParkStorageException {
        if (file == null) {
            throw new IllegalArgumentException("There is no file to restore from");
        }
        if (!file.exists()) {
            // Report the path exactly as the caller gave it: an absolute path
            // would tie the message to one machine and one folder.
            throw new ParkStorageException("No backup file at " + file.getPath());
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new ParkStorageException("Could not read " + file + ": " + e.getMessage(), e);
        }
        if (lines.isEmpty()) {
            throw new ParkStorageException("The backup file " + file + " is empty");
        }
        if (!lines.get(0).startsWith("#")) {
            throw new ParkStorageException("The file " + file + " does not start with a backup header");
        }

        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Visitor> visitorById = new LinkedHashMap<>();
        List<String[]> pendingOperators = new ArrayList<>();
        Park park = new Park(parkNameFrom(lines));
        int skipped = 0;

        // First pass: the objects themselves.
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] fields = line.split("\\" + SEPARATOR, -1);
            String type = fields[0];
            try {
                if ("STAFF".equals(type)) {
                    Staff staff = new Staff(fields[1], fields[2], Integer.parseInt(fields[3]), fields[4]);
                    staffById.put(staff.getId(), staff);
                } else if ("VISITOR".equals(type)) {
                    Visitor visitor = new Visitor(fields[1], fields[2], Integer.parseInt(fields[3]), fields[4]);
                    visitorById.put(visitor.getId(), visitor);
                } else if ("RIDE".equals(type)) {
                    Ride ride = new Ride(fields[1], fields[2], Integer.parseInt(fields[3]));
                    park.register(ride);
                    pendingOperators.add(new String[] {ride.getId(), fields[4]});
                } else if ("SHOW".equals(type)) {
                    Show show = new Show(fields[1], fields[2], Integer.parseInt(fields[3]),
                            Integer.parseInt(fields[4]));
                    park.register(show);
                    pendingOperators.add(new String[] {show.getId(), fields[5]});
                } else if (!"PARK".equals(type) && !isSecondPassRecord(type)) {
                    throw new IllegalArgumentException("unknown record type '" + type + "'");
                }
            } catch (NumberFormatException e) {
                skipped++;
                System.out.println("  Skipped line " + (i + 1) + " (" + line
                        + "): a value that should be a number is not one.");
            } catch (RuntimeException e) {
                skipped++;
                System.out.println("  Skipped line " + (i + 1) + " (" + line + "): " + e.getMessage());
            }
        }

        // Second pass: everything that points at those objects.
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] fields = line.split("\\" + SEPARATOR, -1);
            String type = fields[0];
            try {
                if ("QUEUE".equals(type)) {
                    Attraction attraction = requireAttraction(park, fields[1]);
                    attraction.joinLine(requireVisitor(visitorById, fields[2]));
                } else if ("HISTORY".equals(type)) {
                    Attraction attraction = requireAttraction(park, fields[1]);
                    attraction.recordVisit(requireVisitor(visitorById, fields[2]));
                } else if ("CYCLES".equals(type)) {
                    Attraction attraction = requireAttraction(park, fields[1]);
                    attraction.restoreCycleCount(Integer.parseInt(fields[2]));
                }
            } catch (NumberFormatException e) {
                skipped++;
                System.out.println("  Skipped line " + (i + 1) + " (" + line
                        + "): a value that should be a number is not one.");
            } catch (RuntimeException e) {
                skipped++;
                System.out.println("  Skipped line " + (i + 1) + " (" + line + "): " + e.getMessage());
            }
        }

        // Operators are attached last so a file whose STAFF lines come after its
        // attractions still restores with the right people in charge.
        for (String[] pending : pendingOperators) {
            if (pending[1] == null || pending[1].trim().isEmpty()) {
                continue;
            }
            Staff staff = staffById.get(pending[1]);
            Attraction attraction = park.attractionById(pending[0]);
            if (staff == null) {
                System.out.println("  Operator " + pending[1] + " for attraction " + pending[0]
                        + " is not in the file, so that attraction has no operator.");
            } else if (attraction != null) {
                attraction.assignOperator(staff);
            }
        }

        System.out.println("  Restored " + park.getAttractionCount()
                + (park.getAttractionCount() == 1 ? " attraction" : " attractions") + " from "
                + file + (skipped == 0 ? " with no problems." : "; " + skipped
                + " damaged " + (skipped == 1 ? "line was" : "lines were") + " skipped."));
        return park;
    }

    private static boolean isSecondPassRecord(String type) {
        return "QUEUE".equals(type) || "HISTORY".equals(type) || "CYCLES".equals(type);
    }

    private static String parkNameFrom(List<String> lines) {
        for (int i = 1; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\\" + SEPARATOR, -1);
            if ("PARK".equals(fields[0]) && fields.length >= 2 && !fields[1].trim().isEmpty()) {
                return fields[1];
            }
        }
        return "Restored park";
    }

    private static Attraction requireAttraction(Park park, String id) {
        Attraction attraction = park.attractionById(id);
        if (attraction == null) {
            throw new IllegalArgumentException("no attraction with id " + id);
        }
        return attraction;
    }

    private static Visitor requireVisitor(Map<String, Visitor> visitorById, String id) {
        Visitor visitor = visitorById.get(id);
        if (visitor == null) {
            throw new IllegalArgumentException("no visitor record for id " + id);
        }
        return visitor;
    }
}
