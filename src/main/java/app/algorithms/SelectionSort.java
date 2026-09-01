package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Selection sort - for each position, scan the rest of the list for the
 * smallest remaining element and swap it into place. Always does roughly
 * n^2/2 comparisons no matter how the data starts out, but only does at
 * most n swaps total, which is the usual selling point over bubble sort.
 * /
 */
public class SelectionSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        int n = list.size();

        for (int i = 0; i < n - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < n; j++) {
                if (cmp.compare(list.get(j), list.get(smallest)) < 0) {
                    smallest = j;
                }
            }
            if (smallest != i) {
                T temp = list.get(i);
                list.set(i, list.get(smallest));
                list.set(smallest, temp);
                countSwap();
            }
        }
    }

    @Override
    public String getName() {
        return "Selection Sort";
    }
}
