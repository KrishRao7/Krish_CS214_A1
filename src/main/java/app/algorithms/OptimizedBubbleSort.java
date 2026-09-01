package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Bubble sort with two classic optimizations on top of the plain version:
 *  1. stop as soon as a full pass makes no swaps - the list is sorted
 *  2. shrink the inner loop bound to where the last swap happened, since
 *     everything after that point is already in place
 * Both are cheap to add and usually make a real difference on data that's
 * already partly sorted, which is worth showing next to the plain version.
 */
public class OptimizedBubbleSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        int bound = list.size() - 1;

        while (bound > 0) {
            int lastSwapIndex = 0;
            for (int j = 0; j < bound; j++) {
                T a = list.get(j);
                T b = list.get(j + 1);
                if (cmp.compare(a, b) > 0) {
                    list.set(j, b);
                    list.set(j + 1, a);
                    countSwap();
                    lastSwapIndex = j;
                }
            }
            if (lastSwapIndex == 0) {
                break; // no swaps this pass -> already sorted
            }
            bound = lastSwapIndex;
        }
    }

    @Override
    public String getName() {
        return "Optimized Bubble Sort";
    }
}
