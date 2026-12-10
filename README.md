# Sports Day Results Manager

A console program for the PE department to record Sports Day results, rank each event and calculate the house points table.

> Exemplar project in the style of an IB Computer Science Internal Assessment / A-level NEA. Style: **Java, object-oriented, console menu, hand-written algorithms**.

## Scenario

The client is the Head of PE. Results are currently written on paper at each event and typed into a spreadsheet afterwards. Working out positions and house points by hand is slow and mistakes cause arguments between houses. The client wants a program where results are entered once and the rankings and house table update straight away.

## Success criteria

1. Add athletes with a unique student ID, name, house and year group (7–13).
2. Record a result for an athlete in an event; one result per athlete per event.
3. Support track events (lowest time wins) and field events (longest distance wins).
4. Show the rankings for any event, with equal marks sharing a position.
5. Award 8, 6, 4, 3, 2, 1 points for 1st to 6th and show the house table, highest first.
6. Look up an athlete by ID and show all their results.
7. Reject invalid input without crashing.
8. Save and load all data from a CSV file.

## Running it

Needs Java 17+.

```bash
javac -d out src/*.java
java -cp out Main sample_results.csv   # run with the sample data
java -cp out CompetitionTest           # run the tests
```

## Class design

| Class | Responsibility |
|---|---|
| `Athlete` | Student details, validated in the constructor |
| `Event` | Event name and type (`TRACK` / `FIELD`); decides which mark is better |
| `Result` | One athlete's mark in one event |
| `Competition` | Stores everything; rankings, positions, house table, CSV load/save |
| `Sorter` | Hand-written merge sort (generic, with a `Comparator`) and binary search |
| `Main` | Console menu and validated input |
| `CompetitionTest` | Test runner with no external libraries |

## Techniques used

- OOP: encapsulation (private fields, getters), an `enum`, composition (`Result` has an `Athlete` and an `Event`)
- Polymorphic comparison: `Event.compareMarks` reverses the order for field events
- Merge sort written from scratch – O(n log n) and stable
- Binary search on a list kept sorted by ID (sorted insertion)
- Generics and lambdas (`Comparator<T>`)
- Ties handled with shared positions (1, 2, 2, 4)
- Exceptions for validation; input loops that re-prompt
- File handling: CSV read/write with `java.nio.file`, bad lines skipped and reported

## Testing

| Test | Input | Expected | Result |
|---|---|---|---|
| Track ranking | 12.8, 13.1, 13.1 | Ben 1st, two athletes share 2nd | Pass |
| Field ranking | 4.6, 4.2 | Higher distance 1st | Pass |
| House table | Sample results | Red 18, Blue 16 | Pass |
| Duplicate ID | ID 10 twice | Error | Pass |
| Duplicate result | Same athlete and event | Error | Pass |
| Invalid year | Year 3 | Error | Pass |
| Comma in name | "Smith, J" | Error (would break CSV) | Pass |
| Menu input | "abc", 0, 9 | Re-prompt | Pass |
| Save then load | 3 athletes, 5 results | Same data back | Pass |

## Possible extensions

- Year-group categories with separate rankings
- Records table that flags a new school record
- GUI version (JavaFX) or a web front end
