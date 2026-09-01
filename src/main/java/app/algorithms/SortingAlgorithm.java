package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Common interface every algorithm in this project implements. Three
 * things make this polymorphic:
 *  - it works against List<T>, so the same object can sort an ArrayList
 *    or a LinkedList without caring which one it got
 *  - every algorithm is a SortingAlgorithm<T>, so the benchmark runner and
 *    the race can just hold a list of these and call sort() on each one
 *    without a big if/else chain checking which algorithm it is
 *  - every algorithm is also a Runnable: after prepare(list, comparator)
 *    is called, the algorithm object itself can be handed straight to
 *    `new Thread(algorithm)`, so the sorting logic and the threading
 *    live on the same object rather than in a separate wrapper class.
 *    See RaceVisualizer, which races 7 algorithm instances on 7 real
 *    threads this way.
 */
public interface SortingAlgorithm<T extends Comparable<? super T>> extends Runnable {

    void sort(List<T> list, Comparator<? super T> comparator);

    /**
     * Stores the list/comparator this algorithm will sort when run() is
     * called on a separate thread. Call this before starting the thread.
     */
    void prepare(List<T> list, Comparator<? super T> comparator);

    /** True once the sort started by run() on a worker thread has completed. */
    boolean isDone();

    String getName();

    long getComparisonCount();

    long getSwapCount();

    void resetCounters();
}
