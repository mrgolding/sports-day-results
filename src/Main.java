import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console menu for the Sports Day Results Manager. Usage: java -cp out Main [file.csv] */
public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "results.csv");
        Competition comp = new Competition();
        if (Files.exists(file)) {
            comp.load(file);
            System.out.println("Loaded " + comp.getAthletes().size() + " athletes from " + file);
        }

        while (true) {
            System.out.println("\n=== Sports Day Results ===");
            System.out.println("1. Add athlete");
            System.out.println("2. Record a result");
            System.out.println("3. Event rankings");
            System.out.println("4. House points table");
            System.out.println("5. Look up athlete by ID");
            System.out.println("6. Save and quit");
            int choice = readInt("Choice: ", 1, 6);
            try {
                switch (choice) {
                    case 1 -> addAthlete(comp);
                    case 2 -> recordResult(comp);
                    case 3 -> showRankings(comp);
                    case 4 -> showHouseTable(comp);
                    case 5 -> lookUp(comp);
                    case 6 -> {
                        comp.save(file);
                        System.out.println("Saved to " + file + ". Goodbye.");
                        return;
                    }
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void addAthlete(Competition comp) {
        int id = readInt("Student ID: ", 1, 999999);
        String name = readText("Name: ");
        String house = readText("House: ");
        int year = readInt("Year group (7-13): ", 7, 13);
        comp.addAthlete(new Athlete(id, name, house, year));
        System.out.println("Added.");
    }

    private static void recordResult(Competition comp) {
        int id = readInt("Student ID: ", 1, 999999);
        String eventName = readText("Event: ");
        if (comp.getEvent(eventName) == null) {
            int t = readInt("New event. 1 = track (time), 2 = field (distance): ", 1, 2);
            comp.addEvent(eventName, t == 1 ? Event.Type.TRACK : Event.Type.FIELD);
        }
        double mark = readDouble("Mark (" + comp.getEvent(eventName).getUnit() + "): ");
        comp.addResult(id, eventName, mark);
        System.out.println("Recorded.");
    }

    private static void showRankings(Competition comp) {
        List<Event> events = comp.getEvents();
        if (events.isEmpty()) { System.out.println("No events yet."); return; }
        for (int i = 0; i < events.size(); i++) System.out.println((i + 1) + ". " + events.get(i).getName());
        Event e = events.get(readInt("Event number: ", 1, events.size()) - 1);
        List<Result> ranked = comp.rankings(e.getName());
        int[] pos = Competition.positions(ranked);
        System.out.println("\n" + e.getName());
        for (int i = 0; i < ranked.size(); i++) System.out.printf("%3d. %s%n", pos[i], ranked.get(i));
    }

    private static void showHouseTable(Competition comp) {
        System.out.println("\nHouse      Points");
        for (Map.Entry<String, Integer> row : comp.houseTable()) {
            System.out.printf("%-10s %6d%n", row.getKey(), row.getValue());
        }
    }

    private static void lookUp(Competition comp) {
        Athlete a = comp.findAthlete(readInt("Student ID: ", 1, 999999));
        if (a == null) { System.out.println("Not found."); return; }
        System.out.println(a);
        for (Result r : comp.resultsFor(a)) {
            System.out.printf("  %-12s %.2f%s%n", r.getEvent().getName(), r.getMark(), r.getEvent().getUnit());
        }
    }

    // ---------- validated input ----------
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Please enter a value.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readText(prompt);
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                double d = Double.parseDouble(readText(prompt));
                if (d > 0) return d;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number greater than zero.");
        }
    }
}
