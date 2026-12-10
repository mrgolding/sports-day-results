import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds all athletes, events and results, and works out rankings and house points. */
public class Competition {
    /** Points for 1st to 6th place. */
    public static final int[] POINTS = {8, 6, 4, 3, 2, 1};

    private final List<Athlete> athletes = new ArrayList<>();       // kept sorted by ID
    private final Map<String, Event> events = new LinkedHashMap<>(); // key: lower-case name
    private final List<Result> results = new ArrayList<>();

    // ---------- athletes ----------
    public void addAthlete(Athlete a) {
        if (findAthlete(a.getId()) != null) throw new IllegalArgumentException("ID " + a.getId() + " is already used");
        int i = 0;
        while (i < athletes.size() && athletes.get(i).getId() < a.getId()) i++; // insertion keeps list sorted
        athletes.add(i, a);
    }

    public Athlete findAthlete(int id) { return Sorter.binarySearchById(athletes, id); }

    public List<Athlete> getAthletes() { return athletes; }

    // ---------- events ----------
    public Event getEvent(String name) { return events.get(name.trim().toLowerCase()); }

    public Event addEvent(String name, Event.Type type) {
        Event existing = getEvent(name);
        if (existing != null) return existing;
        Event e = new Event(name, type);
        events.put(name.trim().toLowerCase(), e);
        return e;
    }

    public List<Event> getEvents() { return new ArrayList<>(events.values()); }

    // ---------- results ----------
    public void addResult(int athleteId, String eventName, double mark) {
        Athlete a = findAthlete(athleteId);
        if (a == null) throw new IllegalArgumentException("No athlete with ID " + athleteId);
        Event e = getEvent(eventName);
        if (e == null) throw new IllegalArgumentException("No event called " + eventName);
        for (Result r : results) {
            if (r.getAthlete() == a && r.getEvent() == e) {
                throw new IllegalArgumentException(a.getName() + " already has a result in " + e.getName());
            }
        }
        results.add(new Result(a, e, mark));
    }

    public List<Result> resultsFor(Athlete a) {
        List<Result> out = new ArrayList<>();
        for (Result r : results) if (r.getAthlete() == a) out.add(r);
        return out;
    }

    /** Results for one event, best first. */
    public List<Result> rankings(String eventName) {
        Event e = getEvent(eventName);
        if (e == null) throw new IllegalArgumentException("No event called " + eventName);
        List<Result> inEvent = new ArrayList<>();
        for (Result r : results) if (r.getEvent() == e) inEvent.add(r);
        return Sorter.mergeSort(inEvent, (x, y) -> e.compareMarks(x.getMark(), y.getMark()));
    }

    /** Positions for a ranked list. Equal marks share a position (1, 2, 2, 4 ...). */
    public static int[] positions(List<Result> ranked) {
        int[] pos = new int[ranked.size()];
        for (int i = 0; i < ranked.size(); i++) {
            boolean tie = i > 0 && ranked.get(i).getMark() == ranked.get(i - 1).getMark();
            pos[i] = tie ? pos[i - 1] : i + 1;
        }
        return pos;
    }

    /** Total points per house, highest first. */
    public List<Map.Entry<String, Integer>> houseTable() {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (Athlete a : athletes) totals.putIfAbsent(a.getHouse(), 0);
        for (Event e : events.values()) {
            List<Result> ranked = rankings(e.getName());
            int[] pos = positions(ranked);
            for (int i = 0; i < ranked.size(); i++) {
                if (pos[i] <= POINTS.length) {
                    totals.merge(ranked.get(i).getAthlete().getHouse(), POINTS[pos[i] - 1], Integer::sum);
                }
            }
        }
        return Sorter.mergeSort(new ArrayList<>(totals.entrySet()), (x, y) -> y.getValue() - x.getValue());
    }

    // ---------- file handling ----------
    // CSV columns: id,name,house,year,event,type,mark  (athletes with no results have empty event columns)
    public void load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int n = 1; n < lines.size(); n++) { // skip header
            String line = lines.get(n).trim();
            if (line.isEmpty()) continue;
            String[] f = line.split(",", -1);
            try {
                int id = Integer.parseInt(f[0].trim());
                if (findAthlete(id) == null) addAthlete(new Athlete(id, f[1], f[2], Integer.parseInt(f[3].trim())));
                if (f.length >= 7 && !f[4].isBlank()) {
                    addEvent(f[4], Event.Type.valueOf(f[5].trim().toUpperCase()));
                    addResult(id, f[4], Double.parseDouble(f[6].trim()));
                }
            } catch (RuntimeException ex) { // bad number, bad type, missing column, duplicate ...
                System.out.println("Skipped line " + (n + 1) + ": " + ex.getMessage());
            }
        }
    }

    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,house,year,event,type,mark");
        for (Athlete a : athletes) {
            String who = a.getId() + "," + a.getName() + "," + a.getHouse() + "," + a.getYearGroup();
            List<Result> rs = resultsFor(a);
            if (rs.isEmpty()) lines.add(who + ",,,");
            for (Result r : rs) {
                lines.add(who + "," + r.getEvent().getName() + "," + r.getEvent().getType() + "," + r.getMark());
            }
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
