package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Recursive quicksort using Lomuto partitioning with the last element of
 * each sub-range as the pivot. Deliberately not randomizing the pivot:
 * that means a descending (or already sorted) input drives every
 * partition into an n-1/0 split, which is exactly the O(n^2) worst case
 * we want to be able to demonstrate in the complexity analysis part of
 * the assignment. On the shuffled race data it behaves like normal
 * average-case quicksort, i.e. fast.
 */
public class QuickSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);
        if (list.size() > 1) {
            quickSort(list, 0, list.size() - 1, cmp);
        }
    }

    private void quickSort(List<T> list, int lo, int hi, Comparator<T> cmp) {
        if (lo >= hi) {
            return;
        }
        int p = partition(list, lo, hi, cmp);
        quickSort(list, lo, p - 1, cmp);
        quickSort(list, p + 1, hi, cmp);
    }

    private int partition(List<T> list, int lo, int hi, Comparator<T> cmp) {
        T pivot = list.get(hi);
        int i = lo - 1;
        for (int j = lo; j < hi; j++) {
            if (cmp.compare(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, hi);
        return i + 1;
    }

    private void swap(List<T> list, int i, int j) {
        if (i == j) {
            return;
        }
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
        countSwap();
    }

    @Override
    public String getName() {
        return "Quick Sort";
    }
}
