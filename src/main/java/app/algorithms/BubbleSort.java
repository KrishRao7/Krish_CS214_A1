package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Plain bubble sort - always runs the full n-1 passes over the whole
 * list, no early exit. See OptimizedBubbleSort for the version that
 * stops early once the list is already sorted; comparing the two is
 * the whole point of having both in this assignment.
 */
public class BubbleSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        int n = list.size();

        for (int pass = 0; pass < n - 1; pass++) {
            for (int j = 0; j < n - pass - 1; j++) {
                T a = list.get(j);
                T b = list.get(j + 1);
                if (cmp.compare(a, b) > 0) {
                    list.set(j, b);
                    list.set(j + 1, a);
                    countSwap();
                }
            }
        }
    }

    @Override
    public String getName() {
        return "Bubble Sort";
    }
}
