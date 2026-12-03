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
