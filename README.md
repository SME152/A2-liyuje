# A2-yli198 - Theme Park Attraction and Visitor Management Backbone

PROG2004 Object Oriented Programming, Assessment 2 (2026)

The program models one day at a theme park: the staff who run it, the visitors who
queue for it, the rides and shows that serve them in cycles, the record of who has
been served, a save/restore layer, and a concurrent mode that runs several
attractions at the same time.

There is no menu and no GUI in the Java program. Every method that changes something
prints a line, so running it produces a transcript of the day that can be read from
top to bottom.

![Session timeline](docs/images/session-timeline.png)

## Running it

Requires a JDK (8 or newer; built and tested on JDK 21). From the project root:

```bash
javac -d out src/*.java
java -cp out AssignmentTwo
```

The same two commands work on Windows. For convenience `tools/build.bat` compiles
(and `tools/build.bat -Run` compiles then runs), `tools/build.sh` does the same on
macOS or Linux, and `tools/package.bat` builds the submission zip. The PowerShell
scripts behind the batch files are `tools/build.ps1` and `tools/package.ps1`; the
batch wrappers exist because a restricted execution policy refuses to run an
unsigned `.ps1` directly.

The run writes four things:

| Output | What it is |
| --- | --- |
| Console | the transcript, including the eight parts of the brief |
| `logs/session.journal` | the same day as pipe separated records |
| `web-demo/data/session.js` | the data the optional dashboard loads |
| `data/park-backup.txt` | the park written by Part 7, and read back again |

The test run is a little under 400 lines of console output.

## Where each part of the brief lives

The eight parts are demonstrated one after another inside `AssignmentTwo.main`,
each in its own block with a banner comment.

| Part | Classes introduced | What `main` demonstrates |
| --- | --- | --- |
| 1 - People | `Person`, `Staff`, `Visitor` | staff and visitors printed in full, visitors sorted by age, a rejected bad id and a rejected age, two objects for the same visitor seen as one person |
| 2 - Attractions | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `InspectionRecord`, `InspectionRegister` | a ride, a show and a toilet; operator assigned, handed over and removed; a ride and a toilet inspected, closed during the check and open again afterwards; a show proving it is not inspectable |
| 3 - Waiting line | `WaitingLine` | four visitors join in order, the line is printed, the front visitor is served, the line is printed again, then emptied and asked for one more visitor |
| 4 - Visit history | `VisitHistory`, `VisitorNameTicketComparator` | five visits recorded (one repeat), the history searched and counted, then printed in service order, by age and by name and ticket type |
| 5 - Operating | `Attraction.runCycle`, `Ride`/`Show` refusal rules | a ride refusing with an empty line, two cycles serving 5 visitors, refusing with no operator, refusing while closed for a check, and a show performing to an empty house |
| 6 - Managing the park | `Park` | three attractions registered and one duplicate id refused, lookup by id (found and not found), seats per attraction, park-wide seats and distinct visitors |
| 7 - Backing up | `ParkStorage`, `ParkStorageException` | the park saved, restored into a fresh park and compared field by field, then a deliberately damaged file that loses only its three bad lines, and a missing file |
| 8 - Running concurrently | `ServedCounter`, `CycleRunner`, `Park.runAllConcurrently` | four attractions running two cycles each on a thread pool, then the shared counter compared with the sum of the visit histories |

## Design decisions

**People share one parent.** `Person` holds the id, name and age, validates them, and
implements `equals`/`hashCode` on the id and `Comparable` on age. `Staff` and
`Visitor` add only their own detail (role, ticket type). Two visitor objects with the
same id are one person, which is what lets the visit history and the park's visitor
set agree with each other without extra code.

**The attraction family is a template.** `Attraction` is abstract and owns the queue,
the history, the operator and the cycle count. `runCycle` is `final` and implements
the shared half once: check the rule, take a batch, record it, count the cycle. The
subclasses implement exactly one thing, `refusalReason()`, which is where a ride
("nobody waiting", "closed for inspection", "no operator") and a show ("no operator"
only) genuinely differ.

**Inspection is an interface, not a parent.** A toilet is not an attraction, so
putting inspection on the attraction tree would have been wrong. `Inspectable` is a
small contract - start, record the outcome, report status - that `Ride` and `Toilet`
both implement, and `Staff.performInspection(Inspectable, String)` works on either.
The shared state behind it lives in `InspectionRegister`, so the two unrelated classes
do not duplicate the "closed while being checked" logic.

**Collections are chosen for the job, not by habit.**

| Need | Collection used | Why | Rejected |
| --- | --- | --- | --- |
| Waiting line | `ArrayDeque` | first in first out; add to tail and take from head are constant time, no shifting, no node per visitor | `ArrayList` (removing the head shifts everything), `LinkedList` (slower and allocates per element), any sorted set (the fair order is arrival order) |
| Visit history | `ArrayList` | grows all day, appended at the end, walked from index 0 to display; the same visitor may appear several times | `Set` (would lose repeat visits), `LinkedList` (no benefit for append and index walks) |
| Attraction lookup | `LinkedHashMap` | one step lookup by id instead of scanning a list, and registration order is kept for the printed report | `HashMap` (order would wander), `ArrayList` (linear search) |
| Distinct visitors | `HashSet` | uniqueness by `equals`/`hashCode`, which is the visitor id, so a repeat customer is one person | `ArrayList` + manual scanning |

**Ordering is expressed twice, on purpose.** Natural ordering by age lives in
`Person` and is inherited by `Visitor`; the second order, name then ticket type, is
a separate `Comparator` because it is a different view of the same objects and must
not change the stored order.

**Storage tolerates damage.** The backup is one record per line with a type in the
first field. Restoring reads the lines once into memory, builds staff, visitors and
attractions in a first pass and fills queues, histories, cycle counts and operators in
a second, because those records point at objects that must already exist. A line that
cannot be understood is reported and skipped, so one bad line does not cost the rest of
the park. `try`-with-resources closes the reader and writer on every path, and
`PrintWriter.checkError()` catches a write that failed quietly.

**Concurrency is bounded by ownership.** Each attraction is one task on a fixed thread
pool, so no two threads touch the same queue or history. The only shared variable is
the park's `ServedCounter`, whose `AtomicInteger` makes the increment indivisible;
`invokeAll` starts every task and returns only when all of them have finished, and the
counter is then checked against the sum of the histories.

## The optional dashboard

`web-demo/` is a static page that replays the recorded day. It is not part of the
assessed console program - the Java model is unchanged by it - and it needs no build
step, no server and no internet connection.

Open `web-demo/index.html` in a browser. It has two interactions:

1. **Session timeline** - play, pause, step and scrub through the ten recorded scenes.
   Each attraction card shows its operator, its waiting line, its seats served and its
   cycles, and the "what changed" panel reads the difference between two snapshots as
   sentences. `Space` plays and pauses, the arrow keys step.
2. **Visitor data lab** - the same data as a table you can sort by age, by name and
   ticket type, or by number of visits, search by name or id, and switch between one
   row per person and one row per seat. Attractions can be opened from the list or
   found by typing an identifier, which mirrors the lookup in Part 6.

![Visitor data lab](docs/images/visitor-lab.png)

Data comes from `web-demo/data/session.js`, which `SessionJournal` writes during the
Java run, so the page always shows a real run rather than made up numbers. Re-running
the program refreshes the page's data.

The page also accepts `#lab` and `#s6` in the address to open a view or a scene
directly.

## Layout

```
A2-yli198/
  src/                 Java sources (default package, no external libraries)
  docs/                design notes, the Chinese write-up, video script, checklist
  tools/               build and packaging scripts (batch wrappers plus PowerShell and sh)
  web-demo/            static dashboard (optional, not assessed)
  data/                park backup produced by Part 7
  logs/                session journal produced by the run
  README.md
```

## Commit history

The project was built in the order the brief describes it: the people first, then the
attraction family, then the queue, the history and the cycle rules, then the park, the
storage layer, the concurrent run, and finally the dashboard and the documentation.
`git log --oneline` is the record of that order of work.

## Notes for the marker

- `javac -d out src/*.java` compiles cleanly with no warnings.
- No third party libraries, no build tool, no package declarations: the project opens
  in any IDE as a plain Java project with `AssignmentTwo` as the entry point.
- All comments and identifiers are in English. Every public class and method carries a
  JavaDoc comment; inline comments explain choices rather than restating the code.
