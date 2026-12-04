# A2-liyuje - Theme park attraction and visitor management backbone

**Unit:** PROG2004 Object Oriented Programming
**Assessment:** Assessment 2 - Portfolio/programming (60%)
**Student:** Li Yuje
**Language:** Java (plain `src` folder, no external libraries)
**Java version:** compiles with Java 8 or newer (developed and tested with JDK 21)
**Repository:** <https://github.com/SME152/A2-liyuje>

---

## 1. What this program is

This project is the object model ("the backbone") of a theme park: the staff who run
its attractions, the visitors who queue for them, the rides and shows that serve
visitors in cycles, the record of who has been served, a save/restore layer, and a
concurrent mode that runs several attractions at the same time.

As the brief requires, it is **not** a finished application:

* there is no user interface, no menu and no input,
* the park models a single day of operation,
* a `main` method (`AssignmentTwo`) plays the part of the users: it creates objects,
  exercises their behaviour and prints the result of every operation.

Because there is no screen, the console is the only window into the system, so every
method that changes something prints a line. Running the program produces a transcript
of the day that can be read from top to bottom (a full copy is in
[`docs/demo-output.txt`](docs/demo-output.txt)).

The eight parts of the brief are demonstrated one after another inside `main`, each in
its own block with a banner comment, and each block builds the objects it needs rather
than borrowing the previous block's variables.

## 2. How to compile and run

From the `A2-liyuje` folder (a terminal with a JDK on the `PATH`):

```bash
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

On Windows the two batch files do the same:

```
tools\build.bat          compile only
tools\build.bat -Run     compile and run
tools\package.bat        compile and build A2-liyuje.zip
```

Without a JDK on the `PATH`, any IDE works the same way:

* **Eclipse** - *File > Open Projects from File System*, choose this folder, run `AssignmentTwo`.
* **IntelliJ IDEA** - *File > Open*, mark `src` as the sources root, run `AssignmentTwo`.
* **VS Code** - open this folder with the *Extension Pack for Java* and run `AssignmentTwo`.
* **NetBeans** - *File > New Project > Java with Existing Sources*, set `src` as the source folder.

The classes are in the default package, exactly as the brief asks ("In the `src`
directory, create a class called `AssignmentTwo` containing the `main` method").

A run writes four things:

| Output | What it is |
| --- | --- |
| Console | the transcript of the day, including the eight parts |
| `logs/session.journal` | the same day as pipe separated records |
| `web-demo/data/session.js` | the data the optional dashboard loads (Part 2 below) |
| `data/park-backup.txt` | the park written by Part 7, then read back again |

## 3. The classes and why they exist

| Class | Responsibility | Brief part |
| --- | --- | --- |
| `Person` | Abstract shared identity: numeric id, name, age, validation, equality by id, ordering by age. | 1 |
| `Staff` | A person with a role; carries out inspections on anything `Inspectable`. | 1, 2 |
| `Visitor` | A person with a ticket type; the person who queues. | 1, 3 |
| `Ids` | One place for the "digits only" rule shared by people and attractions. | 1, 2 |
| `Attraction` | Abstract shared attraction state: id, name, seats per cycle, waiting line, visit history, operator, cycles, and the `final runCycle`. | 2, 5 |
| `Ride` | An attraction that can be inspected; refuses a cycle with nobody waiting or while closed. | 2, 5 |
| `Show` | An attraction that is not inspectable; performs to an empty house and still counts a cycle. | 2, 5 |
| `Toilet` | A facility that is **not** an attraction but is inspectable. | 2 |
| `Inspectable` | The inspection contract shared by unrelated types. | 2 |
| `InspectionRecord` | One immutable record of a completed check. | 2 |
| `InspectionRegister` | Inspection state and history, composed into `Ride` and `Toilet`. | 2 |
| `WaitingLine` | The first in, first out queue for one attraction. | 3 |
| `VisitHistory` | Who an attraction served, in service order, plus two display orders. | 4 |
| `VisitorNameTicketComparator` | The second ordering: name, then ticket type; independent of age. | 4 |
| `Park` | Attractions by id, admitted visitors, the park-wide tally, the concurrent run. | 6, 8 |
| `ParkStorage` | Save to a text file and restore from it, tolerating damaged lines. | 7 |
| `ParkStorageException` | The checked failure the caller has to deal with. | 7 |
| `ServedCounter` | The one thread safe total every attraction adds to. | 8 |
| `CycleRunner` | The task that runs one attraction's cycles on a worker thread. | 8 |
| `SessionJournal` | Writes the run as data for the optional dashboard; reads the model only. | extra |
| `AssignmentTwo` | The `main` method: the scripted demonstration of Parts 1-8. | all |

## 4. Design decisions and the reasoning behind them

### Part 1 - the park's people

* **Shared details belong in one place.** Id, name and age are common to staff and
  visitors, so they live in `Person`; the role and the ticket type are not, so they are
  pushed down into `Staff` and `Visitor`.
* **Controlled access = encapsulation.** Every field is private, the two mutable ones
  are only reachable through setters that validate (a name needs a letter and 40
  characters at most, an age is between 0 and 120), and the id is final and checked once
  in the constructor. The demonstration prints a rejected id and a rejected age while the
  object stays untouched.
* **Readable printing** comes from `toString()`, which builds on a `describe()` method the
  subclasses extend, so `Visitor` adds its ticket and `Staff` its role without either
  class repeating the shared part.
* **A second constructor is worthwhile once**: `Visitor(id, name, age)` defaults the
  ticket to a day pass, because that is what almost everybody buys. Adding one for every
  field would just be noise.
* **What makes two visitors the same person is the id**, and nothing else. `equals` and
  `hashCode` are `final` on `Person`, so a subclass cannot break the pair, and a `Set` or
  `List.contains` recognises the same person even when it is holding a different object.
* **Ordering by age is a property of any person**, so `Comparable` is implemented in
  `Person` (age, then name, then id as tie-breakers) and inherited by `Visitor`.

### Part 2 - attractions and inspection

* **The shared attraction state lives in `Attraction`**, written once: identifier, name,
  seats per cycle, the waiting line, the visit history, the operator and the cycle count.
* **A "generic attraction" cannot exist** because `Attraction` is abstract and demands
  `getKind()` and `refusalReason()`, so every kind has to say what running a cycle means
  for it.
* **The identifier is a numeric `String`, final, validated once.** Uniqueness is not a
  property of one object, so it is enforced where the objects meet: `Park.register`
  refuses an id that is already taken.
* **Inspection is an interface, not a parent class.** A toilet is not an attraction, so
  making it extend `Attraction` would have made the model false. `Inspectable` is a small
  contract (close while checking, record the outcome, report the status) that `Ride` and
  `Toilet` both implement, so `staff.performInspection(item, outcome)` accepts either.
* **The contract stops at inspection.** Queues, seats and cycles are not in it, because a
  toilet would have no answer for them - exactly the warning the brief gives.
* **The inspection state is composed, not copied.** `Ride` and `Toilet` have no common
  ancestor, but both need "closed while checked" and "what did the last check say", so
  each owns an `InspectionRegister`. That is the clearest use of composition over
  inheritance in the project.
* **The operator link is a `Staff` reference** with `assignOperator` (which replaces, and
  says so) and `removeOperator`; `null` means nobody is on duty, which is a refusal rather
  than an error.

### Part 3 - the waiting line

* **`ArrayDeque` is the right structure**: visitors are served in arrival order with no
  cap, so add-to-tail and take-from-head must both be cheap, and `ArrayDeque` does both in
  constant time.
* **The alternatives are wrong for stated reasons**: an `ArrayList` shifts every remaining
  element when the head is removed, a `LinkedList` allocates a node per visitor and is
  slower in practice, and any sorted collection would serve people by age or name, which
  is not the rule.
* **The line prints itself**: joining reports the visitor, the attraction and the new
  length; serving reports who was taken; removing from an empty line says nobody is
  waiting instead of failing silently.

### Part 4 - the visit history

* **`ArrayList` fits the access pattern**: the history grows all day with no known size,
  is appended at the end and is walked from index 0 to display. It must **allow
  duplicates**, because riding three times is three visits, so a `Set` would be wrong.
* **Displaying a second order never touches the stored order**: a copy is sorted and
  printed, so the history underneath stays in service order.
* **The second order is fully independent of age**, as the brief asks: a separate
  `Comparator` orders by name, then ticket type, then id. Natural ordering by age stays
  where it belongs, in `Person`.

### Part 5 - operating an attraction

* **The difference between a ride and a show is only the precondition**, so `runCycle` is
  `final` and shared: ask `refusalReason()`, take a batch from the front of the line,
  record each visitor, count the cycle.
* **Each kind supplies its rule and nothing else**: `Ride` refuses with no operator, an
  empty line, or while closed for inspection; `Show` refuses only with no operator,
  because a performance goes ahead in front of an empty house and that empty performance
  still counts as a cycle.
* **The shared method records what it serves**, so no subclass can quietly skip the visit
  history.
* **The demonstration covers both outcomes**: two successful cycles, an empty line, a
  missing operator, a closed ride, and a show with nobody in front of it.

### Part 6 - managing the park

* **`LinkedHashMap` keyed by id** gives a one-step lookup instead of walking a list, and
  keeps registration order so the printed report is stable. `HashMap` would lose that
  order and an `ArrayList` would need a linear search.
* **`HashSet` unites visitors without duplicates**, using the id based `equals`, so a
  visitor attending two attractions is still one person in the park-wide total.
* **Two different counts are reported on purpose**: seats served (a repeat visitor counts
  again) and different visitors (they do not), because management asks both questions.

### Part 7 - backing up and restoring

* **One text file, one record per line, fields separated by `|`**, with the record type in
  the first field: `PARK`, `STAFF`, `VISITOR`, `RIDE`, `SHOW`, `QUEUE`, `HISTORY`,
  `CYCLES`. It can be read in a text editor when a restore goes wrong, which matters more
  than compactness at this size. One file rather than one per attraction keeps the "one
  bad line" behaviour easy to show and reason about.
* **Restoring is two passes** over the same lines: objects first, then the records that
  point at them, because a queue entry cannot be attached before its visitor exists.
  Operators are attached last, so a file whose staff lines appear after its attractions
  still loads.
* **Damage is contained**: a line that cannot be read is reported with its number and
  skipped; the rest of the park still loads. The demonstration damages a file three
  different ways and recovers the other five records.
* **Checked failures force a decision**: `ParkStorageException` is checked, so `main` must
  say what happens when the file is missing, unreadable or not a backup.
* **Resources always close** because the reader and the writer are both in
  `try`-with-resources.
* **A quiet write failure is caught**: `PrintWriter` swallows `IOException`, so
  `checkError()` is tested before the backup is reported as written.

### Part 8 - running the park

* **Each attraction is one task on a fixed thread pool.** Tasks are partitioned by
  attraction, so no two threads touch the same queue or history, and no locking of the
  model is needed.
* **`invokeAll` starts them and returns only when all have finished**, so the final total
  is reported after the last cycle instead of whenever the main thread happens to look.
* **The one shared value is atomic.** `count++` on an `int` is read-add-write, so two
  threads can read the same value and one increase is lost; `ServedCounter` wraps an
  `AtomicInteger`, whose `addAndGet` is indivisible.
* **The result is checked, not assumed**: the demonstration compares the counter with the
  sum of the visit histories and prints that they agree (12 and 12).

## 5. Only the APIs taught in the unit

The brief warns that only concepts covered in the unit may be used, so the solution
sticks to four groups of classes that the unit's modules cover:

| Group | Used for | Classes |
| --- | --- | --- |
| `java.util` collections | queues, histories, lookup, sets | `ArrayDeque`, `ArrayList`, `HashSet`, `LinkedHashMap`, `LinkedHashSet`, `Collections`, `Comparable`, `Comparator` |
| `java.io` | reading and writing the backup and the journal | `File`, `FileWriter`, `FileReader`, `BufferedWriter`, `BufferedReader`, `PrintWriter`, `IOException`, `Closeable` |
| `java.util.concurrent` | Part 8 | `ExecutorService`, `Executors`, `Callable`, `Future`, `ExecutionException`, `AtomicInteger` |
| `String`, `Character`, `Integer` | parsing and validation | `split`, `isDigit`, `parseInt`, `compare` |

There is no JSON library, no build tool, no framework, no stream pipeline, no record or
text block: the source is plain Java 8 code in the default package, which is why it
compiles with any JDK from 8 upwards.

## 6. Collections at a glance

| Need | Collection | Why | Rejected |
| --- | --- | --- | --- |
| Waiting line | `ArrayDeque` | first in first out, constant time at both ends | `ArrayList` (shifts on removal), `LinkedList` (slower, allocates per element), sorted set (wrong rule) |
| Visit history | `ArrayList` | appends, index walks, duplicates allowed | `Set` (loses repeat visits), `LinkedList` (no benefit here) |
| Attraction lookup | `LinkedHashMap` | one-step lookup plus registration order | `HashMap` (order wanders), `ArrayList` (linear search) |
| Distinct visitors | `HashSet` | uniqueness through `equals`/`hashCode` | `ArrayList` with manual scanning |
| Two orderings | `Comparable` + `Comparator` | one natural order, one separate view | a single comparator trying to do both |
| Shared total | `AtomicInteger` | indivisible increment from several threads | plain `int` (loses updates), `synchronized` (heavier than needed for one value) |

## 7. The four pillars in this code

| Pillar | Where it is applied | Why |
| --- | --- | --- |
| **Abstraction** | `Attraction` is abstract with the abstract `getKind()` and `refusalReason()`; `Inspectable` is an interface. | Callers work with "an attraction" or "something inspectable" and never need the concrete kind; an attraction with no cycle rule cannot exist. |
| **Encapsulation** | Private fields, validated setters, final ids, `getWaitingVisitors()` and `getServedVisitors()` returning copies, `InspectionRegister` handing out an unmodifiable list. | Objects cannot be put into an invalid state, and the park's data cannot be edited from outside. |
| **Inheritance** | `Person` -> `Staff`/`Visitor`; `Attraction` -> `Ride`/`Show`. | Shared state, validation and printing are written once; the subclasses add only what differs. |
| **Polymorphism** | `runCycle()` calls the subclass's `refusalReason()`; `performInspection(Inspectable, ...)` accepts a ride or a toilet; `toString()` answers per class; `equals`/`compareTo` are overridden. | The same call behaves correctly for different types, and a new attraction kind needs no change to the park, the storage layer or the concurrent run. |

## 8. The optional dashboard

`web-demo/` is a static page that replays the recorded day. It is **not** the assessed
part of the submission - the Java model is complete and unchanged without it - and it
needs no build step, no server and no network.

Open `web-demo/index.html` in a browser. It offers two interactions:

1. **Session timeline** - play, pause, step and scrub through the ten recorded scenes.
   Each attraction card shows its operator, its waiting line, its seats served and its
   cycles, and the "what changed" panel turns the difference between two snapshots into
   sentences. `Space` plays and pauses; the arrow keys step.
2. **Visitor data lab** - the same data as a table that can be sorted by age, by name and
   ticket type, or by number of visits; searched by name or id; and switched between one
   row per person and one row per seat. Attractions open from the list or by typing an
   identifier, which mirrors the lookup in Part 6.

![Session timeline](docs/images/session-timeline.png)

![Visitor data lab](docs/images/visitor-lab.png)

The data comes from `web-demo/data/session.js`, which `SessionJournal` writes during the
Java run, so the page always shows a real run rather than invented numbers; running the
program again refreshes it. The page also accepts `#lab` and `#s6` in the address to open
a view or a scene directly.

## 9. Limitations (deliberate, per the brief)

* No user interface, no input, and no real staff or visitors: the demonstration drives
  everything from `main`.
* One day only - the park is built, run and saved within a single run of the program.
* The backup holds attractions, operators, queues, histories and cycle counts. Inspection
  records and gate admissions are not saved, because the brief asks for the park's
  attractions and their visitors.
* Inspection results are free text; there is no pass/fail flag to query.
* `ServedCounter` counts seats served since the counter was created, so a restored park
  starts its tally again from zero while its histories still hold yesterday's visits.
* Attractions run a fixed number of cycles in the concurrent demonstration rather than
  running until their queue drains or the park closes.

## 10. Submission checklist

* [x] `src` contains every source file (21 classes) and the project compiles and runs.
* [x] `docs/` contains the design notes, the Chinese write-up, the video script, the
      console transcript and the screenshots.
* [x] Zip the project folder as `A2-liyuje.zip` (`tools\package.bat` does it).
* [x] Push the project to a GitHub repository with descriptive commits:
      <https://github.com/SME152/A2-liyuje>.
* [ ] Run WakaTime while working and attach the report as `docs/A2-liyuje-WakaTime.png`.
* [ ] Record the short (max 5 minute) video, upload it to OneDrive and put the link in the
      comments. `docs/video-script.md` is the outline.
* [ ] Paste the GenAI declaration in the submission comments
      (`docs/genai-declaration.txt` has the two statements from the brief).
