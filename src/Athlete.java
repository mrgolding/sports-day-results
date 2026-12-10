/** A student taking part in Sports Day. */
public class Athlete {
    private final int id;
    private final String name;
    private final String house;
    private final int yearGroup;

    public Athlete(int id, String name, String house, int yearGroup) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (house == null || house.isBlank()) throw new IllegalArgumentException("House is required");
        if (name.contains(",") || house.contains(",")) throw new IllegalArgumentException("Commas are not allowed");
        if (yearGroup < 7 || yearGroup > 13) throw new IllegalArgumentException("Year group must be 7-13");
        this.id = id;
        this.name = name.trim();
        this.house = house.trim();
        this.yearGroup = yearGroup;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getHouse() { return house; }
    public int getYearGroup() { return yearGroup; }

    @Override
    public String toString() {
        return String.format("%-20s %-8s Y%-2d", name, house, yearGroup);
    }
}
