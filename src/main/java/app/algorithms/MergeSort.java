package app.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;

/**
 * Top-down merge sort. The actual split/merge work happens on a plain
 * ArrayList copy of the input, since merge sort wants indexed access for
 * the merge step. Once it's fully sorted, the result gets written back
 * into whatever list the caller originally passed in (ArrayList or
 * LinkedList) using a ListIterator, so we never pay LinkedList's O(n)
 * random-access cost mid-algorithm the way InsertionSort/BubbleSort do.
 */
public class MergeSort<T extends Comparable<? super T>> extends AbstractSortingAlgorithm<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> comparator) {
        resetCounters();
        Comparator<T> cmp = countingComparator(comparator);

        ArrayList<T> buffer = new ArrayList<>(list);
        ArrayList<T> scratch = new ArrayList<>(buffer);
        mergeSort(buffer, scratch, 0, buffer.size() - 1, cmp);

        ListIterator<T> it = list.listIterator();
        for (T value : buffer) {
            it.next();
            it.set(value);
            countSwap();
        }
    }

    private void mergeSort(ArrayList<T> buffer, ArrayList<T> scratch, int lo, int hi, Comparator<T> cmp) {
        if (lo >= hi) {
            return;
        }
        int mid = lo + (hi - lo) / 2;
        mergeSort(buffer, scratch, lo, mid, cmp);
        mergeSort(buffer, scratch, mid + 1, hi, cmp);
        merge(buffer, scratch, lo, mid, hi, cmp);
    }

    private void merge(ArrayList<T> buffer, ArrayList<T> scratch, int lo, int mid, int hi, Comparator<T> cmp) {
        for (int k = lo; k <= hi; k++) {
            scratch.set(k, buffer.get(k));
        }
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                buffer.set(k, scratch.get(j++));
            } else if (j > hi) {
                buffer.set(k, scratch.get(i++));
            } else if (cmp.compare(scratch.get(i), scratch.get(j)) <= 0) {
                buffer.set(k, scratch.get(i++));
            } else {
                buffer.set(k, scratch.get(j++));
            }
            countSwap();
        }
    }

    @Override
    public String getName() {
        return "Merge Sort";
    }
}
