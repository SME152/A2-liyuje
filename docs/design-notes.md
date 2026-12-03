# Design notes

Answers to the design considerations raised in the brief, in the order the brief
raises them, plus the two decisions the brief leaves entirely open.

## Part 1 - People

**How is external code stopped from putting a person into an invalid state?**
Every field is private. The two mutable ones (`name`, `age`) can only be changed
through setters that validate before assigning: a name must contain a letter and fit
in 40 characters, an age must be between 0 and 120, and an id must be digits only,
checked once in the constructor because it is final. The demo in Part 1 shows both
refusals happening while the object stays untouched.

**How does printing an object show all of its details?**
`Person.toString()` builds `Class[id=..., name=..., age=...]` from a `describe()`
method that subclasses extend, so `Visitor` appends its ticket type and `Staff` its
role without either class reimplementing the common part.

**Is a second constructor worth it?**
Yes, in one place only: `Visitor(id, name, age)` defaults the ticket to a day pass,
because that is what almost every visitor buys. A second constructor for every field
would just be noise, so `Staff` has one default (attraction operator) and no more.

**What makes two visitors the same person?**
The id, and nothing else. `Person.equals` compares ids and `hashCode` returns the id's
hash, both `final` so a subclass cannot break the pairing. Two objects built from the
same details are therefore interchangeable to a `Set` or a `List.contains`, which is
what Part 4 and Part 6 depend on.

**How is ordering by age implemented directly in the visitor class?**
`Person implements Comparable<Person>` ordering by age, then name, then id as
tie-breakers. The comparison is a property of any person, so `Visitor` inherits it and
`Collections.sort(visitors)` works with no visitor specific code.

## Part 2 - Attractions and inspection

**Where does the shared attraction state live so it is written once?**
In the abstract `Attraction`: id, name, seats per cycle, the `WaitingLine`, the
`VisitHistory`, the operator and the cycle count, plus the `final runCycle` that uses
them.

**How is a "generic attraction" prevented?**
`Attraction` is abstract and declares `getKind()` and `refusalReason()`, so it cannot
be instantiated and every concrete kind has to answer what running a cycle means for
it.

**What form should the identifier take and where does it live?**
A numeric `String`, final in `Attraction`, validated once by `Ids.requireNumeric`.
Uniqueness is not a property of one object, so it is enforced where the objects are
collected: `Park.register` refuses an id that is already taken.

**How can the shared machinery live in one place while each kind supplies its own
rule?**
`runCycle` is a template method: it asks `refusalReason()` first, and only the
subclasses answer that. `Ride` returns a reason for no operator, an empty line or a
running inspection; `Show` only checks the operator, because a performance goes ahead
in front of an empty house.

**How is the link to a staff member modelled so it can be assigned or removed?**
`Attraction` holds a `Staff` reference with `assignOperator` (which replaces and says
so) and `removeOperator`. `null` means nobody is on duty, which the cycle rule treats
as a refusal rather than an error.

**What does Java provide for a reusable contract shared by unrelated types?**
An interface. `Inspectable` is implemented by `Ride` (which is an `Attraction`) and by
`Toilet` (which is not), so `staff.performInspection(item, outcome)` works on both.
The contract holds only inspection behaviour - starting, recording, reporting status -
and deliberately nothing about queues or cycles, because a toilet would have no answer
for those.

**What belongs in that contract?**
Being closed while the check runs, recording the outcome, and reporting the current
status. What does not belong: seats per cycle, waiting lines, operators, or anything
else that only makes sense for an attraction.

## Part 3 - The waiting line

**Which data structure models this behaviour, and why is it a better fit than the
alternatives?**
`ArrayDeque` used as a queue. Visitors are served in arrival order with no fixed
capacity, so add-to-tail and take-from-head must both be cheap: `ArrayDeque` does both
in constant time. An `ArrayList` would shift every remaining element when the head is
removed, a `LinkedList` allocates a node per visitor and is slower in practice, and a
sorted collection would serve people by age or name, which is not the rule.

**How is the whole line displayed in the order they are waiting?**
`WaitingLine.display()` walks the deque with an enhanced `for` loop, which for an
`ArrayDeque` iterates from head to tail, and prints a numbered list.

**What feedback is given when a visitor joins, when the next is served, and when the
operation cannot be performed?**
Joining reports the visitor, the attraction and the new line length. Serving reports
who was taken. Removing from an empty line prints that nobody is waiting instead of
returning silently or throwing.

## Part 4 - The visit history

**Which collection stores the history, and why that one?**
`ArrayList`. It grows with no known size, appends at the end, and is only ever read by
walking from the start. A `Set` would be actively wrong, because the same visitor may
legitimately be served several times; `LinkedList` offers nothing here.

**What is the idiomatic way to walk a collection one element at a time?**
The enhanced `for` loop over the list, which is what the display methods use.

**How can you tell whether a visitor already appears, and what does "the same"
mean?**
`List.contains` with the `equals`/`hashCode` inherited from `Person`, so a second
object with the same id is found. The demo shows exactly that: a freshly built
`Visitor("311", ...)` is reported as already in the history.

**Which additional mechanism orders the second set of attributes?**
A separate `Comparator`, `VisitorNameTicketComparator`, ordering by name then ticket
type then id. It does not touch age at all, which is what the brief asks for, and it
is applied to a copy so the stored order never changes.

## Part 5 - Operating an attraction

**How does "run a cycle" differ between a ride and a show, and how is that structured?**
The difference is only the precondition. `Ride.refusalReason()` refuses with no
operator, with an empty line, or while closed for inspection; `Show.refusalReason()`
refuses only with no operator. Everything after the check - taking a batch, moving it
into the history, counting the cycle - is inherited and final.

**Where does the number of visitors served per cycle live?**
In `Attraction` as `seatsPerCycle`, fixed at construction and validated to be at least
one, because it is shared by both kinds even though the numbers differ.

**How do the waiting line and the visit history work together?**
`takeNextVisitors(seats)` pulls from the head of the queue and `recordVisit` appends to
the history, so a visitor leaves the line and enters the record in the same cycle.

**Does the demonstration exercise the successful and refused cases?**
Both: two successful cycles, an empty line, a missing operator, a closed ride, and a
show performed with nobody in front of it.

## Part 6 - Managing the park

**Which structure lets the park look up an attraction by identifier in one step?**
A `Map` keyed by id. `LinkedHashMap` is used rather than `HashMap` so the printed
report keeps registration order while the lookup stays constant time.

**Which built-in collection unites visitors without duplicates, and how does it decide?**
`HashSet`, using `equals`/`hashCode`, which reduce to the visitor id. The demo shows a
second object for an existing visitor being admitted without changing the count, and a
visitor attending two attractions counting once in the park-wide total.

**Which collections preserve order, which enforce uniqueness, which look up by key?**
`ArrayList`/`ArrayDeque` preserve order, `HashSet` enforces uniqueness, `HashMap`/
`LinkedHashMap` look up by key, and `LinkedHashMap` does the last two plus insertion
order. Each one is used where that property is the requirement.

## Part 7 - Backing up and restoring

**How are checked I/O failures dealt with rather than crashing the program?**
`ParkStorage` declares `ParkStorageException` (checked) and `main` catches it. A
missing file, an unreadable file, an empty file and a file without the backup header
each produce a clear message, and the program carries on.

**What happens when a line is not in the expected format?**
The line is reported with its number and skipped, and the rest of the file is still
loaded. The damaged-file demonstration in Part 7 loses exactly the three bad lines out
of nine good ones.

**How is it guaranteed that files and resources are always closed?**
`try`-with-resources on both the reader and the writer closes them on every exit path,
including exceptions. Because `PrintWriter` swallows `IOException`, the writer's
`checkError()` flag is tested before the backup is reported as written.

**One file or one per attraction?**
One file. The park is small, the whole thing is written and read at once, and a single
file makes the "one bad line" behaviour easy to show and easy to reason about. The
cost is that the whole file is rewritten on each save, which is irrelevant at this
size.

**What does the format look like?**
One record per line, fields separated by `|`, the first field naming the record type:
`PARK`, `STAFF`, `VISITOR`, `RIDE`, `SHOW`, `QUEUE`, `HISTORY`, `CYCLES`. Restoring
uses two passes so records can refer to objects built in the first pass, and attaches
operators last so a file whose staff lines appear after its attractions still loads.

## Part 8 - Running the park

**How can several attractions run at the same time instead of one after another?**
Each attraction is handed to a worker thread. `Park.runAllConcurrently` submits one
`CycleRunner` task per attraction to a fixed thread pool.

**How does the program wait for every attraction to finish?**
`ExecutorService.invokeAll` blocks until every task has completed and returns their
results in order, so the final total is reported only after the last cycle.

**What can go wrong with a shared total, and how is it made correct?**
`count++` on an `int` is read-add-write, so two threads can read the same value and one
increase is lost. `ServedCounter` uses `AtomicInteger.addAndGet`, which is indivisible.
The demo then checks the counter against the sum of the visit histories and prints
that they agree.

**Does Java offer a ready-made way to hand the work to a pool?**
Yes: `Executors.newFixedThreadPool` plus `invokeAll`, instead of creating `Thread`
objects by hand and joining them one by one.

**Why is no further locking needed?**
Tasks are partitioned by attraction: each task mutates only its own queue and history,
and the single shared value is atomic. Ownership does the work that a lock would
otherwise have to.
