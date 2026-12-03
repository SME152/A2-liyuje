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

        Staff rideOperator = new Staff("103", "Maya Chen", 34, Staff.ROLE_OPERATOR);
        Staff stageOperator = new Staff("104", "Owen Wright", 29, Staff.ROLE_OPERATOR);
        Staff safetyOfficer = new Staff("105", "Ravi Patel", 41, Staff.ROLE_INSPECTOR);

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
        safetyOfficer.performInspection(gateToilets, "Deep cleaned and restocked");
        System.out.println("  Status: " + gateToilets.getInspectionStatus());

        // A show is deliberately not inspectable: there is no machinery on the
        // stage, so the contract does not apply to it.
        System.out.println("  The Dolphin Show can be inspected: " + (dolphinShow instanceof Inspectable));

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
        thunder.runCycle();
        skyWheel.runCycle();
        harbour.runCycle();

        System.out.println();
        park.displayAttractions();
        System.out.println();
        park.displayServedReport();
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
}
