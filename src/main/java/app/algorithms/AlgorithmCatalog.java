package app.algorithms;

import java.util.List;

/**
 * Small helper so the "list of all 7 algorithms" doesn't get copy-pasted
 * into Main, BenchmarkRunner, ComplexityAnalyzer and RaceVisualizer
 * separately. Returns brand new instances every call - the counters on
 * each algorithm object are mutable state, so anywhere multiple
 * algorithms might run at once (the race) needs its own fresh set.
 */
public final class AlgorithmCatalog {

    private AlgorithmCatalog() { }

    public static List<SortingAlgorithm<app.University>> newSet() {
        return List.of(
                new InsertionSort<>(),
                new BubbleSort<>(),
                new OptimizedBubbleSort<>(),
                new SelectionSort<>(),
                new MergeSort<>(),
                new QuickSort<>(),
                new BuiltInSort<>()
        );
    }
}
