package app.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Base class that all the sorting algorithms share. It keeps track of
 * how many comparisons and swaps happened during the last sort() call,
 * and it makes every algorithm directly Runnable - the same pattern as
 * `class Greet implements Runnable { public void run() {...} }`:
 * call prepare(list, comparator) once, then hand the algorithm object
 * itself to `new Thread(algorithm)` and start() it. run() does the
 * actual sort() and flips isDone() to true when finished, so a caller
 * on another thread (e.g. RaceVisualizer's Swing timer) can poll
 * progress without needing a separate wrapper/callback class.
 */
public abstract class AbstractSortingAlgorithm<T extends Comparable<? super T>>
        implements SortingAlgorithm<T>, Runnable {

    // volatile because the race visualizer reads these from the Swing
    // thread while the sort itself is running on a worker thread
    protected volatile long comparisons = 0;
    protected volatile long swaps = 0;

    private volatile List<T> preparedList;
    private volatile Comparator<? super T> preparedComparator;
    private volatile boolean done = false;

    @Override
    public void prepare(List<T> list, Comparator<? super T> comparator) {
        this.preparedList = list;
        this.preparedComparator = comparator;
        this.done = false;
    }

    /**
     * Runs on whatever thread calls it (a real worker thread when this
     * algorithm object is passed to `new Thread(algorithm)`). Sorts the
     * list handed to prepare(), then marks this algorithm done.
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[" + threadName + "] started - algorithm=" + getName()
                + ", thread id=" + Thread.currentThread().getId()
                + ", n=" + (preparedList == null ? 0 : preparedList.size()));
        sort(preparedList, preparedComparator);
        done = true;
        System.out.println("[" + threadName + "] finished - algorithm=" + getName()
                + ", comparisons=" + comparisons + ", swaps=" + swaps);
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public long getComparisonCount() {
        return comparisons;
    }

    @Override
    public long getSwapCount() {
        return swaps;
    }

    @Override
    public void resetCounters() {
        comparisons = 0;
        swaps = 0;
    }

    // wraps the caller's comparator so every compare() gets counted,
    // without every algorithm having to remember to do it manually
    protected Comparator<T> countingComparator(Comparator<? super T> comparator) {
        return (a, b) -> {
            comparisons++;
            return comparator.compare(a, b);
        };
    }

    protected void countSwap() {
        swaps++;
    }
}
