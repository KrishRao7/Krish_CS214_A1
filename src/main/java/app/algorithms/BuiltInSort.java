package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Just calls List.sort(), which under the hood is a stable adaptive merge
 * sort (TimSort) for objects. Comparisons still get counted since the
 * comparator we hand it is wrapped, but the JDK doesn't expose how many
 * element moves it makes internally, so swaps stays at 0 for this one -
 * mentioned in the README rather than pretending we can measure it.
 */
public class BuiltInSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        list.sort(cmp);
    }

    @Override
    public String getName() {
        return "Java Built-in Sort";
    }
}
