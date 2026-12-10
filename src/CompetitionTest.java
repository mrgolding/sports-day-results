import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Simple test runner (no libraries needed). Run: java -cp out CompetitionTest */
public class CompetitionTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) passed++;
        else { failed++; System.out.println("FAIL: " + name); }
    }

    private static boolean throwsError(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    private static Competition sample() {
        Competition c = new Competition();
        c.addAthlete(new Athlete(30, "Ana", "Red", 9));
        c.addAthlete(new Athlete(10, "Ben", "Blue", 9));
        c.addAthlete(new Athlete(20, "Cai", "Red", 10));
        c.addEvent("100m", Event.Type.TRACK);
        c.addEvent("Long Jump", Event.Type.FIELD);
        c.addResult(30, "100m", 13.1);
        c.addResult(10, "100m", 12.8);
        c.addResult(20, "100m", 13.1);
        c.addResult(30, "Long Jump", 4.2);
        c.addResult(10, "Long Jump", 4.6);
        return c;
    }

    public static void main(String[] args) throws Exception {
        Competition c = sample();

        // merge sort and binary search
        List<Integer> sorted = Sorter.mergeSort(List.of(5, 3, 9, 1, 3), Integer::compare);
        check("merge sort", sorted.equals(List.of(1, 3, 3, 5, 9)));
        check("athletes kept sorted by ID", c.getAthletes().get(0).getId() == 10);
        check("binary search finds", c.findAthlete(20).getName().equals("Cai"));
        check("binary search misses", c.findAthlete(99) == null);

        // rankings: track lower is better, field higher is better
        List<Result> sprint = c.rankings("100m");
        check("track winner", sprint.get(0).getAthlete().getName().equals("Ben"));
        check("tie shares position", Competition.positions(sprint)[2] == 2);
        check("field winner", c.rankings("long jump").get(0).getAthlete().getName().equals("Ben"));

        // house points: Blue 8+8 = 16, Red 6+6 (tie) + 6 = 18
        List<Map.Entry<String, Integer>> table = c.houseTable();
        check("house table order", table.get(0).getKey().equals("Red") && table.get(0).getValue() == 18);
        check("house table points", table.get(1).getValue() == 16);

        // validation
        check("duplicate ID rejected", throwsError(() -> c.addAthlete(new Athlete(10, "Dup", "Red", 8))));
        check("duplicate result rejected", throwsError(() -> c.addResult(10, "100m", 12.0)));
        check("unknown athlete rejected", throwsError(() -> c.addResult(77, "100m", 12.0)));
        check("bad year rejected", throwsError(() -> new Athlete(5, "X", "Red", 3)));
        check("comma rejected", throwsError(() -> new Athlete(5, "Smith, J", "Red", 8)));
        check("zero mark rejected", throwsError(() -> c.addResult(20, "Long Jump", 0)));

        // save then load gives the same data
        Path tmp = Files.createTempFile("results", ".csv");
        c.save(tmp);
        Competition reloaded = new Competition();
        reloaded.load(tmp);
        check("reload athletes", reloaded.getAthletes().size() == 3);
        check("reload results", reloaded.houseTable().get(0).getValue() == 18);

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
