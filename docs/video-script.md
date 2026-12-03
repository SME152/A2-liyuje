# Video script (5 minutes)

Record the screen with the code open and the console output visible in a second
window. Read the short lines, then show the code behind them. Timings are a guide;
the whole thing must stay under five minutes.

---

## 0:00 - 0:25 Opening

> "This is my Assessment 2 project, a theme park attraction and visitor management
> backbone in Java. There is no GUI: the program builds the model in code and every
> method that changes something prints a line, so the console is the transcript of
> the day. I will show the four pillars of OOP first, then the collections, then run
> it."

Show `AssignmentTwo.main` briefly: eight banner-commented blocks, one per part.

## 0:25 - 1:10 Encapsulation

Open `Person.java`.

> "Encapsulation here means the fields are private and the only way in is a setter
> that validates. The id is final and checked once in the constructor. The name must
> contain a letter, the age must be between 0 and 120. External code can read a
> person but it cannot leave one in an invalid state."

Show the Part 1 console lines where a bad id and a negative age are refused while the
object stays unchanged.

> "`Visitor` adds the ticket type on top, and `equals`/`hashCode` are final on the id,
> so two objects with the same id are the same person."

## 1:10 - 2:05 Inheritance

Open `Attraction.java`, then `Ride.java` and `Show.java`.

> "`Attraction` is abstract and holds everything an attraction of any kind needs: the
> id, the seats per cycle, the waiting line, the visit history, the operator and the
> cycle count. `Ride` and `Show` inherit all of that and add only what differs - the
> ride is inspectable, the show has a duration."

Point at `Person` → `Staff`/`Visitor` as the second use of inheritance.

## 2:05 - 2:45 Polymorphism

Stay in `Attraction`, show `runCycle`.

> "`runCycle` is final and shared. It asks `refusalReason()` whether a cycle may
> start, takes a batch from the front of the line, records each visitor and counts the
> cycle. The only thing the subclasses supply is that rule. In `Ride` it refuses with
> no operator, an empty line, or a ride closed for inspection. In `Show` it only
> refuses with no operator, because a performance goes ahead in front of an empty
> house."

Run or show the console: the same `runCycle()` call refuses at the ride and performs at
the show.

## 2:45 - 3:25 Abstraction and the interface

Open `Inspectable.java` and `Toilet.java`.

> "Inspection is an interface, not a parent class. A toilet is not an attraction, so
> giving it `Attraction` as a parent would be wrong. It implements `Inspectable`
> directly, and `Staff.performInspection(Inspectable, String)` takes either a ride or a
> toilet without knowing which. The shared state - closed while the check runs, the
> record of the outcome - lives in one `InspectionRegister`, which both of them own.
> That is composition instead of copying."

Show the console: the ride closes during its check and reopens, then the toilet goes
through the same staff method, and the show reports that it cannot be inspected at all.

## 3:25 - 4:15 Collections

> "Each collection is picked for the job."

- `WaitingLine` - `ArrayDeque`: "first in first out, add at the tail, take from the
  head, both constant time. An `ArrayList` would shift everyone when the head leaves."
- `VisitHistory` - `ArrayList`: "appends all day and allows the same visitor twice,
  because riding three times is three visits. A `Set` would be wrong here."
- `Park` - `LinkedHashMap` keyed by id: "one step lookup instead of scanning, and it
  keeps registration order for the report."
- `HashSet` for distinct visitors: "it uses the id based `equals`, so the same person
  attending two attractions still counts once."

Show Part 6 console: seats per attraction, park-wide seats, distinct visitors.

## 4:15 - 4:40 Storage and concurrency

> "Part 7 writes the park to a text file, one record per line, and reads it back in two
> passes: objects first, then the records that point at them. A bad line is reported
> and skipped, so one damaged line does not cost the rest of the park. Part 8 hands
> each attraction to a thread pool and waits with `invokeAll`; the only shared value is
> an `AtomicInteger` counter, and at the end it matches the sum of the histories."

Show the last console lines: `Seats counted by the shared counter: 12`,
`Seats found in the visit histories: 12`, `Both agree: true`.

## 4:40 - 5:00 Close

> "The optional dashboard replays this same run in a browser - the Java program writes
> the data file as it runs - but the assessed part is the console program. The
> repository has one commit per step of the build, and the README maps every part of
> the brief to the classes that implement it."

---

## Before recording

- Close the IDE's clutter: one file per pane, readable font size.
- Pre-run once so `out/` is current and the console text is already scrolled where you
  want it.
- Practise once with a timer; the code tour is easy to over-run.
- Say the four pillar names out loud as you reach them - the rubric looks for them.
