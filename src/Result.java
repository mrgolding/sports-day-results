/** One athlete's mark in one event. */
public class Result {
    private final Athlete athlete;
    private final Event event;
    private final double mark;

    public Result(Athlete athlete, Event event, double mark) {
        if (mark <= 0) throw new IllegalArgumentException("Mark must be greater than zero");
        this.athlete = athlete;
        this.event = event;
        this.mark = mark;
    }

    public Athlete getAthlete() { return athlete; }
    public Event getEvent() { return event; }
    public double getMark() { return mark; }

    @Override
    public String toString() {
        return String.format("%s %8.2f%s", athlete, mark, event.getUnit());
    }
}
