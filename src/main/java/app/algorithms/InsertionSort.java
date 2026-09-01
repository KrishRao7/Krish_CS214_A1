package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Standard insertion sort. Takes each element and walks it backwards
 * into the already-sorted part of the list.
 *
 * Worth noting: this uses list.get(i) / list.set(i, v), which is O(1) on
 * an ArrayList but O(n) on a LinkedList since there's no direct indexing.
 * That's on purpose - it's part of why LinkedList ends up so much slower
 * for this algorithm in the benchmark results.
 */
public class InsertionSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        int n = list.size();

        for (int i = 1; i < n; i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                countSwap();
                j--;
            }
            list.set(j + 1, key);
        }
    }

    @Override
    public String getName() {
        return "Insertion Sort";
    }
}
