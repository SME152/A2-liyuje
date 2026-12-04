import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Writes a machine readable transcript of the run, one scene per part.
 *
 * <p>The console output is for a person reading it; this class writes the same
 * day as data. Two files come out of it: a plain journal that a person can read,
 * and a small script that the optional dashboard in {@code web-demo} loads in a
 * browser. The dashboard has no way of running Java itself, so the program hands
 * it a snapshot of the park at the end of every part and the page replays those
 * snapshots.</p>
 *
 * <p>Nothing here changes the model: every value is read from the objects that
 * have just been demonstrated. A failure to write the journal prints one warning
 * and is then ignored, because a missing data file must never stop the assessed
 * program from running.</p>
 */
public final class SessionJournal implements Closeable {

    private static final String TEXT_HEADER = "# A2-liyuje session journal v1";
    private static final String SEP = "|";

    private final File scriptFile;
    private final PrintWriter textOut;
    private final boolean enabled;

    /** One finished scene per part, already turned into JSON. */
    private final List<String> sceneBlocks = new ArrayList<>();

    /** The scene currently being filled. */
    private final List<String> scenePeople = new ArrayList<>();
    private final List<String> sceneAttractions = new ArrayList<>();
    private final Set<String> seenInScene = new HashSet<>();
    private int scenePart;
    private String sceneTitle = "";
    private boolean sceneOpen;
    private int sceneCounter;

    private SessionJournal(File scriptFile, PrintWriter textOut, boolean enabled) {
        this.scriptFile = scriptFile;
        this.textOut = textOut;
        this.enabled = enabled;
    }

    /**
     * Opens the journal files.
     *
     * @param textFile   the readable transcript
     * @param scriptFile the data file the dashboard loads
     * @return a journal, disabled if the files could not be opened
     */
    public static SessionJournal start(File textFile, File scriptFile) {
        try {
            File textFolder = textFile.getParentFile();
            if (textFolder != null && !textFolder.exists()) {
                textFolder.mkdirs();
            }
            File scriptFolder = scriptFile.getParentFile();
            if (scriptFolder != null && !scriptFolder.exists()) {
                scriptFolder.mkdirs();
            }
            PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(textFile)));
            writer.println(TEXT_HEADER);
            System.out.println("  Session journal: " + textFile + " and " + scriptFile + ".");
            return new SessionJournal(scriptFile, writer, true);
        } catch (IOException e) {
            System.out.println("  Session journal disabled: " + e.getMessage());
            return new SessionJournal(scriptFile, null, false);
        }
    }

    /** Starts a new scene for one part of the demonstration. */
    public void beginScene(int part, String title) {
        closeScene();
        scenePart = part;
        sceneTitle = title == null ? "" : title;
        sceneOpen = true;
        sceneCounter = 0;
        scenePeople.clear();
        sceneAttractions.clear();
        seenInScene.clear();
        if (enabled) {
            textOut.println("SCENE" + SEP + part + SEP + sceneTitle);
        }
    }

    /** Adds people to the current scene. Called once per part for Part 1. */
    public void capturePeople(Person... people) {
        if (people == null) {
            return;
        }
        for (Person person : people) {
            addPerson(person);
        }
    }

    /**
     * Adds attractions to the current scene and, with them, the operator and the
     * visitors they hold. Every visitor in a queue or a history is captured once
     * per scene even if several attractions point at the same person.
     */
    public void captureAttractions(Attraction... attractions) {
        if (attractions == null) {
            return;
        }
        for (Attraction attraction : attractions) {
            addAttraction(attraction);
        }
        if (enabled) {
            textOut.println("COUNTER" + SEP + sceneCounter);
        }
    }

    private void addPerson(Person person) {
        if (person == null) {
            return;
        }
        String kind = person instanceof Staff ? "STAFF" : "VISITOR";
        if (!seenInScene.add(kind + ":" + person.getId())) {
            return;
        }
        String extra;
        if (person instanceof Staff) {
            extra = ((Staff) person).getRole();
        } else {
            extra = ((Visitor) person).getTicketType();
        }
        scenePeople.add("{\"kind\":\"" + escape(kind) + "\",\"id\":\"" + escape(person.getId())
                + "\",\"name\":\"" + escape(person.getName()) + "\",\"age\":" + person.getAge()
                + ",\"extra\":\"" + escape(extra) + "\"}");
        if (enabled) {
            textOut.println("PERSON" + SEP + kind + SEP + person.getId() + SEP + person.getName()
                    + SEP + person.getAge() + SEP + extra);
        }
    }

    private void addAttraction(Attraction attraction) {
        if (attraction == null || !seenInScene.add("ATTR:" + attraction.getId())) {
            return;
        }
        if (attraction.hasOperator()) {
            addPerson(attraction.getOperator());
        }
        for (Visitor visitor : attraction.getWaitingVisitors()) {
            addPerson(visitor);
        }
        for (Visitor visitor : attraction.getServedVisitors()) {
            addPerson(visitor);
        }
        sceneCounter += attraction.getVisitCount();

        String operatorId = attraction.hasOperator() ? attraction.getOperator().getId() : "";
        // A ride can be closed for a check, which the dashboard shows as a badge.
        String inspection = attraction instanceof Ride
                ? ((Ride) attraction).getInspectionStatus() : "";
        String queueIds = idsOf(attraction.getWaitingVisitors());
        String servedIds = idsOf(attraction.getServedVisitors());
        sceneAttractions.add("{\"id\":\"" + escape(attraction.getId())
                + "\",\"kind\":\"" + escape(attraction.getKind())
                + "\",\"name\":\"" + escape(attraction.getName())
                + "\",\"seats\":" + attraction.getSeatsPerCycle()
                + ",\"cycles\":" + attraction.getCyclesCompleted()
                + ",\"operator\":\"" + escape(operatorId)
                + "\",\"operatorName\":\"" + escape(attraction.hasOperator()
                        ? attraction.getOperator().getName() : "")
                + "\",\"inspection\":\"" + escape(inspection)
                + "\",\"queue\":[" + quoteList(attraction.getWaitingVisitors())
                + "],\"served\":[" + quoteList(attraction.getServedVisitors()) + "]}");
        if (enabled) {
            textOut.println("ATTR" + SEP + attraction.getId() + SEP + attraction.getKind() + SEP
                    + attraction.getName() + SEP + attraction.getSeatsPerCycle() + SEP
                    + attraction.getCyclesCompleted() + SEP + operatorId + SEP + queueIds + SEP
                    + servedIds + SEP + inspection);
        }
    }

    /** Finishes a scene and turns it into its JSON block. */
    private void closeScene() {
        if (!sceneOpen) {
            return;
        }
        StringBuilder block = new StringBuilder();
        block.append("    {\"part\":").append(scenePart)
                .append(",\"title\":\"").append(escape(sceneTitle))
                .append("\",\"counter\":").append(sceneCounter)
                .append(",\"people\":[").append(join(scenePeople))
                .append("],\"attractions\":[").append(join(sceneAttractions)).append("]}");
        sceneBlocks.add(block.toString());
        sceneOpen = false;
    }

    private String buildScript() {
        StringBuilder script = new StringBuilder();
        script.append("/* Generated by AssignmentTwo. Replay data for the dashboard. */\n");
        script.append("window.PARK_SESSION = {\n");
        script.append("  \"scenes\": [\n");
        for (int i = 0; i < sceneBlocks.size(); i++) {
            script.append(sceneBlocks.get(i));
            script.append(i < sceneBlocks.size() - 1 ? ",\n" : "\n");
        }
        script.append("  ]\n};\n");
        return script.toString();
    }

    /**
     * Closes the transcript and writes the dashboard's data file. Safe to call
     * on a journal that was never opened.
     */
    @Override
    public void close() {
        if (!enabled) {
            return;
        }
        closeScene();
        textOut.flush();
        textOut.close();
        try (PrintWriter scriptOut = new PrintWriter(
                new BufferedWriter(new FileWriter(scriptFile)))) {
            scriptOut.print(buildScript());
            scriptOut.flush();
            if (scriptOut.checkError()) {
                throw new IOException("the data file could not be written completely");
            }
            System.out.println("  Session journal closed with " + sceneBlocks.size() + " scenes.");
        } catch (IOException e) {
            System.out.println("  Could not write " + scriptFile + ": " + e.getMessage());
        }
    }

    private static String idsOf(List<Visitor> visitors) {
        StringBuilder ids = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (ids.length() > 0) {
                ids.append(',');
            }
            ids.append(visitor.getId());
        }
        return ids.toString();
    }

    private static String quoteList(List<Visitor> visitors) {
        StringBuilder quoted = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (quoted.length() > 0) {
                quoted.append(',');
            }
            quoted.append('"').append(escape(visitor.getId())).append('"');
        }
        return quoted.toString();
    }

    private static String join(List<String> parts) {
        StringBuilder joined = new StringBuilder();
        for (String part : parts) {
            if (joined.length() > 0) {
                joined.append(',');
            }
            joined.append(part);
        }
        return joined.toString();
    }

    /** Escapes the few characters that would break a JSON string. */
    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"' || c == '\\') {
                escaped.append('\\').append(c);
            } else if (c == '\n') {
                escaped.append("\\n");
            } else if (c < 0x20) {
                escaped.append(' ');
            } else {
                escaped.append(c);
            }
        }
        return escaped.toString();
    }
}
