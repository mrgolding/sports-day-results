/** A Sports Day event. Track events are timed (lower is better); field events are measured (higher is better). */
public class Event {
    public enum Type { TRACK, FIELD }

    private final String name;
    private final Type type;

    public Event(String name, Type type) {
        this.name = name.trim();
        this.type = type;
    }

    public String getName() { return name; }
    public Type getType() { return type; }
    public String getUnit() { return type == Type.TRACK ? "s" : "m"; }

    /** Negative if mark a is a better performance than mark b. */
    public int compareMarks(double a, double b) {
        return type == Type.TRACK ? Double.compare(a, b) : Double.compare(b, a);
    }
}
