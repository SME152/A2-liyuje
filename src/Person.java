/**
 * Identity and behaviour that every person in the park shares.
 *
 * <p>Staff and visitors are both people, so the three mandatory details and the
 * rules that keep them sensible are written here once instead of being copied
 * into two unrelated classes. The class is abstract because the park never
 * creates a plain "person": only the two concrete roles exist.</p>
 *
 * <p>All fields are private and are only reachable through validated setters.
 * Outside code can read a person's details but has no way to leave one holding
 * a blank name or a negative age.</p>
 */
public abstract class Person implements Comparable<Person> {

    /** Longest name we accept, so a pasted paragraph cannot become a name. */
    private static final int MAX_NAME_LENGTH = 40;

    /** Upper bound for the age of anybody in this model. */
    private static final int MAX_AGE = 120;

    private final String id;
    private String name;
    private int age;

    /**
     * Creates a person from the three details every person must have.
     *
     * @param id   numeric identifier, digits only
     * @param name the person's name
     * @param age  age in whole years
     * @throws IllegalArgumentException if a value is missing or out of range
     */
    protected Person(String id, String name, int age) {
        this.id = checkId(id);
        setName(name);
        setAge(age);
    }

    /**
     * Rejects anything that is not a numeric identifier. The park relies on ids
     * being digits only, and a bad id is much easier to catch at construction
     * time than in a queue three hours later.
     */
    private static String checkId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Person id is required");
        }
        String trimmed = id.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException("Person id must be digits only: " + id);
            }
        }
        return trimmed;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    /**
     * Renames the person. A name has to contain at least one letter; a visitor
     * called "1234" is always a data entry mistake.
     */
    public final void setName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Person name is required");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be blank");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Person name is too long: " + trimmed.length() + " characters");
        }
        boolean hasLetter = false;
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isLetter(trimmed.charAt(i))) {
                hasLetter = true;
                break;
            }
        }
        if (!hasLetter) {
            throw new IllegalArgumentException("Person name needs at least one letter: " + name);
        }
        this.name = trimmed;
    }

    public final int getAge() {
        return age;
    }

    /** Changes the age, refusing values a real person could not have. */
    public final void setAge(int age) {
        if (age < 0 || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between 0 and " + MAX_AGE + ": " + age);
        }
        this.age = age;
    }

    /**
     * Orders people youngest first. Age is the only field both roles share and
     * the brief asks for visitors in age order, so the natural order belongs on
     * the shared parent and {@link Visitor} inherits it without extra code.
     * Name and then id are used as tie-breakers so the order is stable and two
     * visitors of the same age never swap places between runs.
     */
    @Override
    public int compareTo(Person other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare a person with null");
        }
        int byAge = Integer.compare(age, other.age);
        if (byAge != 0) {
            return byAge;
        }
        int byName = name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return id.compareTo(other.id);
    }

    /**
     * Two people are the same person when they carry the same id. This is the
     * rule the park needs later: a visitor standing in two queues is still one
     * visitor, and a collection must not count them twice.
     *
     * <p>The method is final so a subclass cannot quietly break the contract it
     * shares with {@link #hashCode()}.</p>
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Person person = (Person) other;
        return id.equals(person.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }

    /** Builds the common part of a printable description, used by subclasses. */
    protected String describe() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }

    /** Prints every stored detail in one readable line. */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + describe() + "]";
    }
}
