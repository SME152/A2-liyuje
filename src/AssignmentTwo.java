import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry point for the theme park backbone.
 *
 * <p>The program has no menu and takes no input: it builds the park's objects
 * in code and lets their own log messages describe what happened. Every method
 * that changes something prints a line, so the console output reads as a
 * transcript of the day.</p>
 *
 * <p>The eight parts of the assessment are demonstrated one after another
 * inside {@link #main(String[])}, each in its own commented block. The blocks
 * are independent: every one of them builds the objects it needs rather than
 * relying on a previous block, which is what makes it possible to judge each
 * part on its own.</p>
 *
 * @author Yujie Li
 * @version 1.0
 */
public class AssignmentTwo {

    public static void main(String[] args) {

        // The journal written next to the console output is what the optional
        // dashboard in web-demo replays. It only reads the model, and the run
        // carries on if the files cannot be written.
        SessionJournal journal = SessionJournal.start(
                new File("logs", "session.journal"),
                new File("web-demo/data", "session.js"));

        // ---------------------------------------------------------------
        // Part 1 - Modelling the park's people
        // ---------------------------------------------------------------
        printHeader("Part 1", "Modelling the park's people");

        Staff operator = new Staff("101", "Maya Chen", 34, Staff.ROLE_OPERATOR);
        Staff inspector = new Staff("102", "Ravi Patel", 41, Staff.ROLE_INSPECTOR);
        System.out.println("Staff   " + operator);
        System.out.println("Staff   " + inspector);

        Visitor aiko = new Visitor("201", "Aiko Tanaka", 22);
        Visitor ben = new Visitor("202", "Ben Carter", 35, Visitor.TICKET_ANNUAL);
        Visitor chloe = new Visitor("203", "Chloe Nguyen", 9, Visitor.TICKET_GROUP);
        Visitor diego = new Visitor("204", "Diego Ramos", 47);
        Visitor ella = new Visitor("205", "Ella Novak", 30, Visitor.TICKET_ANNUAL);
        Visitor finn = new Visitor("206", "Finn O'Brien", 22);
        System.out.println("Visitor " + aiko);
        System.out.println("Visitor " + ben);
        System.out.println("Visitor " + chloe);
        System.out.println("Visitor " + diego);
        System.out.println("Visitor " + ella);
        System.out.println("Visitor " + finn);

        // The gate hands the group over in the order they walked up, which is
        // deliberately not age order. Sorting uses the natural ordering that
        // Visitor inherits from Person.
        List<Visitor> gateGroup = new ArrayList<>();
        gateGroup.add(diego);
        gateGroup.add(chloe);
        gateGroup.add(ella);
        gateGroup.add(aiko);
        gateGroup.add(ben);
        gateGroup.add(finn);

        System.out.println();
        System.out.println("Visitors as they arrived:");
        printNumberedVisitors(gateGroup);

        Collections.sort(gateGroup);
        System.out.println("Visitors sorted by age (youngest first):");
        printNumberedVisitors(gateGroup);

        // Same id means same person, which is what the park will lean on when
        // it must not count a repeat customer twice.
        Visitor aikoAgain = new Visitor("201", "Aiko Tanaka", 22);
        System.out.println();
        System.out.println("A second object for visitor 201 counts as the same person: "
                + aiko.equals(aikoAgain));

        // Encapsulation: the fields can be read anywhere but a bad value is
        // refused at the door instead of corrupting the object.
        System.out.println();
        try {
            new Visitor("20A", "Broken Id", 20);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused to create a visitor -> " + e.getMessage());
        }
        try {
            aiko.setAge(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused to change an age    -> " + e.getMessage());
        }
        System.out.println("Visitor 201 is untouched: " + aiko);

        journal.beginScene(1, "Modelling the park's people");
        journal.capturePeople(operator, inspector, aiko, ben, chloe, diego, ella, finn);

        // ---------------------------------------------------------------
        // Part 2 - Modelling the park's attractions
        // ---------------------------------------------------------------
        printHeader("Part 2", "Modelling the park's attractions");

        Ride coaster = new Ride("501", "Dragon Coaster", 4);
        Show dolphinShow = new Show("502", "Dolphin Show", 30, 25);
        Toilet gateToilets = new Toilet("601", "Main Gate Toilets", true);
        System.out.println("Built " + coaster);
        System.out.println("Built " + dolphinShow);
        System.out.println("Built " + gateToilets);

        Staff rideOperator = new Staff("103", "Nadia Farouk", 34, Staff.ROLE_OPERATOR);
        Staff stageOperator = new Staff("104", "Owen Wright", 29, Staff.ROLE_OPERATOR);
        Staff safetyOfficer = new Staff("105", "Priya Raman", 41, Staff.ROLE_INSPECTOR);

        // Nothing can run until somebody is put in charge of it.
        System.out.println();
        coaster.assignOperator(rideOperator);
        dolphinShow.assignOperator(stageOperator);

        // The same post can be handed over, or left empty.
        coaster.assignOperator(stageOperator);
        coaster.removeOperator();
        System.out.println("  Dragon Coaster has an operator: " + coaster.hasOperator());
        coaster.assignOperator(rideOperator);

        // A ride is inspectable, so it closes while a check is under way and
        // reopens afterwards. Visitors cannot board in between.
        System.out.println();
        coaster.beginInspection(safetyOfficer);
        System.out.println("  Ride open to visitors while the check runs: " + coaster.isOpenForUse());
        coaster.completeInspection(safetyOfficer, "Wheel bearings replaced, restraints checked");
        System.out.println("  Ride open again afterwards: " + coaster.isOpenForUse());

        // A toilet is not an attraction, but it honours the same contract, so
        // the very same staff method looks after it.
        InspectionRecord toiletCheck = safetyOfficer.performInspection(gateToilets,
                "Deep cleaned and restocked");
        System.out.println("  Recorded: " + toiletCheck);
        System.out.println("  Status: " + gateToilets.getInspectionStatus());

        // Both items keep their own record of every check, so the state of an
        // attraction can be audited without asking the person who checked it.
        System.out.println("  Inspection records: ride "
                + coaster.getInspectionRegister().getInspectionCount()
                + ", toilet " + gateToilets.getInspectionRegister().getInspectionCount() + ".");

        // A show is deliberately not inspectable: there is no machinery on the
        // stage, so the contract does not apply to it.
        System.out.println("  The Dolphin Show can be inspected: " + (dolphinShow instanceof Inspectable));

        journal.beginScene(2, "Modelling the park's attractions");
        journal.captureAttractions(coaster, dolphinShow);

        // ---------------------------------------------------------------
        // Part 3 - The waiting line
        // ---------------------------------------------------------------
        printHeader("Part 3", "The waiting line");

        Ride rapids = new Ride("503", "River Rapids", 6);
        Visitor lineOne = new Visitor("301", "Grace Kim", 26);
        Visitor lineTwo = new Visitor("302", "Hugo Silva", 38);
        Visitor lineThree = new Visitor("303", "Iris Chen", 19);
        Visitor lineFour = new Visitor("304", "Jonah Blake", 44);

        System.out.println("Four visitors join " + rapids.label() + " in this order:");
        rapids.joinLine(lineOne);
        rapids.joinLine(lineTwo);
        rapids.joinLine(lineThree);
        rapids.joinLine(lineFour);
        System.out.println();
        rapids.displayWaitingLine();

        journal.beginScene(3, "The waiting line");
        journal.captureAttractions(rapids);

        System.out.println();
        System.out.println("The visitor at the front is served next:");
        rapids.removeNextVisitor();
        System.out.println();
        rapids.displayWaitingLine();

        System.out.println();
        System.out.println("Emptying the line one visitor at a time:");
        while (!rapids.isWaitingLineEmpty()) {
            rapids.removeNextVisitor();
        }

        // Removing from an empty line is not an error, but it must still say
        // something useful instead of failing silently.
        System.out.println();
        rapids.removeNextVisitor();

        // ---------------------------------------------------------------
        // Part 4 - The visit history
        // ---------------------------------------------------------------
        printHeader("Part 4", "The visit history");

        Show circus = new Show("504", "Starlight Circus", 40, 35);
        Visitor amara = new Visitor("311", "Amara Osei", 31, Visitor.TICKET_ANNUAL);
        Visitor bruno = new Visitor("312", "Bruno Costa", 17);
        Visitor chenWei = new Visitor("313", "Chen Wei", 31);
        Visitor dara = new Visitor("314", "Dara Novak", 8, Visitor.TICKET_GROUP);

        System.out.println("Recording everybody the circus serves today:");
        circus.recordVisit(amara);
        circus.recordVisit(bruno);
        circus.recordVisit(chenWei);
        circus.recordVisit(dara);
        // Amara comes back for the evening show, so she appears a second time.
        circus.recordVisit(amara);

        System.out.println();
        circus.reportHasServed(amara);
        // A different object with the same id still means the same person.
        Visitor amaraAgain = new Visitor("311", "Amara Osei", 31, Visitor.TICKET_ANNUAL);
        circus.reportHasServed(amaraAgain);
        circus.reportVisitCount();
        circus.reportDistinctVisitorCount();

        System.out.println();
        circus.displayVisitHistory();
        System.out.println();
        circus.displayVisitHistoryByAge();
        System.out.println();
        circus.displayVisitHistoryByNameThenTicket();

        journal.beginScene(4, "The visit history");
        journal.captureAttractions(circus);

        // ---------------------------------------------------------------
        // Part 5 - Operating an attraction
        // ---------------------------------------------------------------
        printHeader("Part 5", "Operating an attraction");

        Ride twist = new Ride("505", "Comet Twist", 3);
        Show parade = new Show("506", "Sunset Parade", 12, 20);
        Staff twistOperator = new Staff("106", "Nina Petrov", 37, Staff.ROLE_OPERATOR);
        Staff paradeOperator = new Staff("107", "Tomas Reyes", 45, Staff.ROLE_OPERATOR);
        twist.assignOperator(twistOperator);
        parade.assignOperator(paradeOperator);

        Visitor rideOne = new Visitor("321", "Leo Marsh", 24);
        Visitor rideTwo = new Visitor("322", "Mina Sato", 28);
        Visitor rideThree = new Visitor("323", "Noah Berger", 12, Visitor.TICKET_GROUP);
        Visitor rideFour = new Visitor("324", "Olivia Grant", 33);
        Visitor rideFive = new Visitor("325", "Pavel Horak", 51);
        Visitor rideSix = new Visitor("326", "Quinn Doyle", 19);

        System.out.println();
        System.out.println("Before any cycle: waiting=" + twist.getWaitingLineSize()
                + ", served=" + twist.getVisitCount() + ", cycles=" + twist.getCyclesCompleted());

        // A ride with nothing to do refuses politely instead of pretending.
        System.out.println();
        System.out.println("A ride whose line is empty:");
        twist.runCycle();

        System.out.println();
        System.out.println("Five visitors join Comet Twist, then it runs two cycles:");
        twist.joinLine(rideOne);
        twist.joinLine(rideTwo);
        twist.joinLine(rideThree);
        twist.joinLine(rideFour);
        twist.joinLine(rideFive);
        twist.runCycle();
        twist.runCycle();

        System.out.println();
        System.out.println("The same ride, now with an empty line again:");
        twist.runCycle();

        // No operator means no cycle, even with people waiting.
        System.out.println();
        System.out.println("With the operator taken away:");
        twist.removeOperator();
        twist.joinLine(rideSix);
        twist.runCycle();

        // And a ride under inspection is closed, so the queue has to keep
        // waiting even though an operator is back on duty.
        System.out.println();
        System.out.println("With the ride closed for an inspection:");
        twist.assignOperator(twistOperator);
        Staff rideInspector = new Staff("108", "Sofia Almeida", 39, Staff.ROLE_INSPECTOR);
        twist.beginInspection(rideInspector);
        twist.runCycle();
        twist.completeInspection(rideInspector, "Track bolts torqued, harnesses re-tested");
        System.out.println();
        System.out.println("After the inspection:");
        twist.runCycle();

        // A show is the opposite rule: it performs to an empty house and the
        // empty performance is still a cycle.
        System.out.println();
        System.out.println("A show with nobody waiting still performs:");
        parade.runCycle();
        System.out.println();
        System.out.println("Then four visitors arrive for the next performance:");
        parade.joinLine(rideOne);
        parade.joinLine(rideTwo);
        parade.joinLine(rideThree);
        parade.joinLine(rideFour);
        parade.runCycle();

        System.out.println();
        System.out.println("After all of that:");
        System.out.println("  Comet Twist: " + twist);
        System.out.println("  Sunset Parade: " + parade);
        System.out.println();
        twist.displayWaitingLine();
        parade.displayVisitHistory();

        journal.beginScene(5, "Operating an attraction");
        journal.captureAttractions(twist, parade);

        // ---------------------------------------------------------------
        // Part 6 - Managing the park
        // ---------------------------------------------------------------
        printHeader("Part 6", "Managing the park");

        Park park = new Park("Southern Cross Fun Park");
        Ride thunder = new Ride("701", "Thunder Loop", 4);
        Show harbour = new Show("702", "Harbour Lights", 25, 18);
        Ride skyWheel = new Ride("703", "Sky Wheel", 6);
        park.register(thunder);
        park.register(harbour);
        park.register(skyWheel);

        // Identifiers must stay unique, so a second attraction claiming 701 is
        // turned away rather than silently overwriting the first one.
        try {
            park.register(new Ride("701", "Thunder Loop Copy", 3));
        } catch (IllegalArgumentException e) {
            System.out.println("  Refused the duplicate id -> " + e.getMessage());
        }

        System.out.println();
        park.findAttraction("702");
        park.findAttraction("999");
        System.out.println("  The park knows attraction 703: " + park.hasAttraction("703"));

        Staff thunderOperator = new Staff("109", "Kenji Watanabe", 44, Staff.ROLE_OPERATOR);
        Staff harbourOperator = new Staff("110", "Lucia Ferrer", 33, Staff.ROLE_OPERATOR);
        Staff wheelOperator = new Staff("111", "Marco Bassi", 47, Staff.ROLE_OPERATOR);
        thunder.assignOperator(thunderOperator);
        harbour.assignOperator(harbourOperator);
        skyWheel.assignOperator(wheelOperator);

        Visitor rosa = new Visitor("801", "Rosa Delgado", 27);
        Visitor samuel = new Visitor("802", "Samuel Okoro", 39);
        Visitor tia = new Visitor("803", "Tia Brennan", 15, Visitor.TICKET_GROUP);
        Visitor uma = new Visitor("804", "Uma Krishnan", 52);
        Visitor victor = new Visitor("805", "Victor Hale", 21);
        Visitor wen = new Visitor("806", "Wen Li", 30);

        System.out.println();
        park.admit(rosa);
        park.admit(samuel);
        park.admit(tia);
        park.admit(uma);
        park.admit(victor);
        park.admit(wen);
        // Rosa comes back in through the gate holding a second visitor object.
        // The park already knows her, so the tally does not move.
        park.admit(new Visitor("801", "Rosa Delgado", 27));

        // Rosa also shows up in two attractions, which must not inflate the
        // park-wide count of different people.
        System.out.println();
        thunder.joinLine(rosa);
        thunder.joinLine(samuel);
        thunder.joinLine(tia);
        thunder.joinLine(uma);
        skyWheel.joinLine(rosa);
        skyWheel.joinLine(victor);
        skyWheel.joinLine(wen);
        harbour.joinLine(rosa);
        harbour.joinLine(samuel);

        System.out.println();
        journal.beginScene(6, "Queues filling before the first cycles");
        journal.captureAttractions(thunder, harbour, skyWheel);

        thunder.runCycle();
        skyWheel.runCycle();
        harbour.runCycle();

        System.out.println();
        park.displayAttractions();
        System.out.println();
        park.displayServedReport();

        journal.beginScene(6, "After one cycle at each attraction");
        journal.captureAttractions(thunder, harbour, skyWheel);

        // ---------------------------------------------------------------
        // Part 7 - Backing up and restoring the park
        // ---------------------------------------------------------------
        printHeader("Part 7", "Backing up and restoring the park");

        Park harbourPark = new Park("Blue Harbour Park");
        Ride cometCoaster = new Ride("901", "Comet Coaster", 2);
        Show waterShow = new Show("902", "Water and Light Show", 15, 22);
        harbourPark.register(cometCoaster);
        harbourPark.register(waterShow);

        Staff cometOperator = new Staff("121", "Iris Novak", 36, Staff.ROLE_OPERATOR);
        Staff showOperator = new Staff("122", "Pieter Vos", 48, Staff.ROLE_OPERATOR);
        cometCoaster.assignOperator(cometOperator);
        waterShow.assignOperator(showOperator);

        Visitor isaac = new Visitor("921", "Isaac Newman", 23);
        Visitor jade = new Visitor("922", "Jade Whitlock", 34, Visitor.TICKET_ANNUAL);
        Visitor kai = new Visitor("923", "Kai Lindqvist", 11, Visitor.TICKET_GROUP);
        Visitor lena = new Visitor("924", "Lena Moreau", 29);
        Visitor milo = new Visitor("925", "Milo Duarte", 17);

        cometCoaster.joinLine(isaac);
        cometCoaster.joinLine(jade);
        cometCoaster.joinLine(kai);
        waterShow.joinLine(lena);
        waterShow.joinLine(milo);

        // Two seats per cycle, so Kai is still in the line when the day is
        // saved: the file has to preserve a line and a history that differ.
        cometCoaster.runCycle();
        waterShow.runCycle();

        System.out.println();
        System.out.println("The park before saving:");
        harbourPark.displayAttractions();
        String stateBeforeSaving = stateSignature(harbourPark);

        File backupFile = new File("data", "park-backup.txt");
        try {
            ParkStorage.save(harbourPark, backupFile);
            Park restored = ParkStorage.restore(backupFile);
            System.out.println();
            System.out.println("The park after restoring that file:");
            restored.displayAttractions();
            System.out.println();
            System.out.println("Restored park matches the saved park: "
                    + stateBeforeSaving.equals(stateSignature(restored)));
        } catch (ParkStorageException e) {
            System.out.println("  The park could not be backed up: " + e.getMessage());
        }

        // A damaged file must not cost the rest of the park's data.
        System.out.println();
        System.out.println("A damaged backup file:");
        File damagedFile = new File("data", "park-damaged.txt");
        writeDamagedBackup(damagedFile);
        try {
            Park recovered = ParkStorage.restore(damagedFile);
            System.out.println("  Carried on with " + recovered.getAttractionCount()
                    + (recovered.getAttractionCount() == 1 ? " attraction" : " attractions")
                    + " from that file.");
        } catch (ParkStorageException e) {
            System.out.println("  Could not restore the damaged file: " + e.getMessage());
        }

        // A missing file is reported in the same calm way.
        System.out.println();
        try {
            ParkStorage.restore(new File("data", "no-such-backup.txt"));
        } catch (ParkStorageException e) {
            System.out.println("  Handled a missing file: " + e.getMessage());
        }

        journal.beginScene(7, "Backing up and restoring the park");
        journal.captureAttractions(cometCoaster, waterShow);

        // ---------------------------------------------------------------
        // Part 8 - Running the park concurrently
        // ---------------------------------------------------------------
        printHeader("Part 8", "Running the park concurrently");

        Park riverside = new Park("Riverside Adventures");
        Ride canyonRacer = new Ride("951", "Canyon Racer", 3);
        Ride creekRapids = new Ride("952", "Creek Rapids", 4);
        Show riverbankShow = new Show("953", "Riverbank Show", 20, 15);
        Show lanternParade = new Show("954", "Lantern Parade", 10, 12);
        riverside.register(canyonRacer);
        riverside.register(creekRapids);
        riverside.register(riverbankShow);
        riverside.register(lanternParade);

        Staff crewOne = new Staff("141", "Ade Balogun", 30, Staff.ROLE_OPERATOR);
        Staff crewTwo = new Staff("142", "Bethan Pryce", 26, Staff.ROLE_OPERATOR);
        Staff crewThree = new Staff("143", "Carlo Rinaldi", 35, Staff.ROLE_OPERATOR);
        Staff crewFour = new Staff("144", "Dagny Holm", 42, Staff.ROLE_OPERATOR);
        canyonRacer.assignOperator(crewOne);
        creekRapids.assignOperator(crewTwo);
        riverbankShow.assignOperator(crewThree);
        lanternParade.assignOperator(crewFour);

        String[] crowdNames = {
            "Elena Rossi", "Faisal Rahman", "Greta Jansen", "Hyun Park",
            "Imani Cole", "Jonas Weber", "Kavya Nair", "Liam Doyle",
            "Mira Haddad", "Nils Andersen", "Oona Kelly", "Pablo Serrano"
        };
        Visitor[] crowd = new Visitor[crowdNames.length];
        for (int i = 0; i < crowd.length; i++) {
            crowd[i] = new Visitor(String.valueOf(1001 + i), crowdNames[i], 16 + i);
        }

        // Enough visitors for two full cycles at the first ride, a short line at
        // the second, two people for one show and nobody at all for the other.
        for (int i = 0; i < 6; i++) {
            canyonRacer.joinLine(crowd[i]);
        }
        for (int i = 6; i < 10; i++) {
            creekRapids.joinLine(crowd[i]);
        }
        riverbankShow.joinLine(crowd[10]);
        riverbankShow.joinLine(crowd[11]);

        System.out.println();
        journal.beginScene(8, "Queues filled for the parallel run");
        journal.captureAttractions(canyonRacer, creekRapids, riverbankShow, lanternParade);

        long runStarted = System.currentTimeMillis();
        riverside.runAllConcurrently(2);
        long runMillis = System.currentTimeMillis() - runStarted;

        System.out.println();
        riverside.displayServedReport();
        System.out.println("  Seats counted by the shared counter: " + riverside.getServedCounterTotal());
        System.out.println("  Seats found in the visit histories: " + riverside.getTotalSeatsServed());
        System.out.println("  Both agree: "
                + (riverside.getServedCounterTotal() == riverside.getTotalSeatsServed()));
        System.out.println("  The concurrent run took " + runMillis + " ms.");

        journal.beginScene(8, "After the parallel run");
        journal.captureAttractions(canyonRacer, creekRapids, riverbankShow, lanternParade);
        journal.close();
    }

    /**
     * Prints a banner so the eight parts are easy to find in a long console
     * transcript.
     */
    private static void printHeader(String part, String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(part.toUpperCase() + " - " + title);
        System.out.println("============================================================");
    }

    /** Prints a list of visitors with a running number and their details. */
    private static void printNumberedVisitors(List<Visitor> visitors) {
        for (int i = 0; i < visitors.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + visitors.get(i));
        }
    }

    /**
     * Writes a backup that is deliberately damaged in three different ways, so
     * the restore can be seen skipping the bad lines and keeping the good ones.
     */
    private static void writeDamagedBackup(File file) {
        try (PrintWriter writer = new PrintWriter(
                new BufferedWriter(new FileWriter(file)))) {
            writer.println("# A2-liyuje theme park backup v1");
            writer.println("PARK|Salvage Park");
            writer.println("STAFF|131|Noor Haddad|31|Attraction operator");
            writer.println("VISITOR|931|Otto Fischer|44|Day pass");
            writer.println("RIDE|903|Old Mill|3|131");
            // A seat count that is not a number.
            writer.println("RIDE|904|Half Built Ride|many|131");
            // A record type this version of the program does not know.
            writer.println("ATTRACTION|905|Mystery Machine|2|131");
            // A queue entry for a visitor who is not in the file.
            writer.println("QUEUE|903|999");
            writer.println("QUEUE|903|931");
            writer.println("CYCLES|903|4");
            writer.println("HISTORY|903|931");
        } catch (IOException e) {
            System.out.println("  Could not write the damaged test file: " + e.getMessage());
        }
    }

    /**
     * Describes the parts of a park that a backup has to preserve: which
     * attractions exist, how many seats a cycle serves, who operates them, the
     * full details of the visitors waiting and served, and how many cycles have
     * run. Comparing two of these strings is how the restore is checked in
     * Part 7, and because the visitor details are included the check is not
     * satisfied by the right ids alone.
     */
    private static String stateSignature(Park park) {
        StringBuilder signature = new StringBuilder();
        for (Attraction attraction : park.getAttractions()) {
            signature.append(attraction.getId()).append('/')
                    .append(attraction.getKind()).append('/')
                    .append(attraction.getName()).append('/')
                    .append(attraction.getSeatsPerCycle()).append('/')
                    .append(attraction.getOperator() == null ? "none"
                            : attraction.getOperator().getName() + '('
                                    + attraction.getOperator().getId() + ')')
                    .append('/').append(visitorDetails(attraction.getWaitingVisitors()))
                    .append('/').append(visitorDetails(attraction.getServedVisitors()))
                    .append('/').append(attraction.getCyclesCompleted()).append('\n');
        }
        return signature.toString();
    }

    /**
     * Writes id, name, age and ticket for each visitor, in list order, so a
     * restored park can be compared with the saved one field by field.
     */
    private static String visitorDetails(List<Visitor> visitors) {
        StringBuilder details = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (details.length() > 0) {
                details.append(',');
            }
            details.append(visitor.getId()).append(':')
                    .append(visitor.getName()).append(':')
                    .append(visitor.getAge()).append(':')
                    .append(visitor.getTicketType());
        }
        return details.toString();
    }
}
