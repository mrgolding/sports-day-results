import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Hand-written algorithms used by the program (instead of the library versions). */
public final class Sorter {
    private Sorter() { }

    /** Merge sort: O(n log n) and stable, so tied marks keep their original order. */
    public static <T> List<T> mergeSort(List<T> items, Comparator<T> cmp) {
        if (items.size() <= 1) return new ArrayList<>(items);
        int mid = items.size() / 2;
        List<T> left = mergeSort(items.subList(0, mid), cmp);
        List<T> right = mergeSort(items.subList(mid, items.size()), cmp);

        List<T> merged = new ArrayList<>(items.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) merged.add(left.get(i++));
            else merged.add(right.get(j++));
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    /** Binary search for an athlete ID in a list already sorted by ID. Returns null if not found. */
    public static Athlete binarySearchById(List<Athlete> sortedById, int id) {
        int low = 0, high = sortedById.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int midId = sortedById.get(mid).getId();
            if (midId == id) return sortedById.get(mid);
            if (midId < id) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }
}
