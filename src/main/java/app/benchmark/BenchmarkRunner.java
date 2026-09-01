package app.benchmark;

import app.University;
import app.algorithms.AlgorithmCatalog;
import app.algorithms.SortingAlgorithm;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * Runs every algorithm on both ArrayList and LinkedList, 30 times each
 * with a fresh shuffle before every run, and collects best/worst/mean/
 * median stats from the results.
 *
 * Each trial shuffles the data once and hands that exact same order to
 * every algorithm/structure combination (a fresh copy each time, since
 * sorting is in-place), so the only thing that differs within a trial
 * is the algorithm and the structure - not the input.
 */
public class BenchmarkRunner {

    private static final int DEFAULT_TRIALS = 30;

    private final List<University> sourceData;
    private final Comparator<University> comparator;

    public BenchmarkRunner(List<University> sourceData) {
        this(sourceData, University.BY_NAME);
    }

    public BenchmarkRunner(List<University> sourceData, Comparator<University> comparator) {
        this.sourceData = sourceData;
        this.comparator = comparator;
    }

    public LinkedHashMap<String, BenchmarkResult> runAll(int trials) {
        List<SortingAlgorithm<University>> algorithms = AlgorithmCatalog.newSet();

        LinkedHashMap<String, BenchmarkResult> results = new LinkedHashMap<>();
        for (SortingAlgorithm<University> algo : algorithms) {
            results.put(key(algo.getName(), "ArrayList"), new BenchmarkResult(algo.getName(), "ArrayList"));
            results.put(key(algo.getName(), "LinkedList"), new BenchmarkResult(algo.getName(), "LinkedList"));
        }

        Random random = new Random();
        for (int trial = 1; trial <= trials; trial++) {
            List<University> shuffledOrder = new ArrayList<>(sourceData);
            Collections.shuffle(shuffledOrder, random);

            for (SortingAlgorithm<University> algo : algorithms) {
                runOne(algo, new ArrayList<>(shuffledOrder), results.get(key(algo.getName(), "ArrayList")));
                runOne(algo, new LinkedList<>(shuffledOrder), results.get(key(algo.getName(), "LinkedList")));
            }
            System.out.println("Trial " + trial + "/" + trials + " complete.");
        }
        return results;
    }

    public LinkedHashMap<String, BenchmarkResult> runAll() {
        return runAll(DEFAULT_TRIALS);
    }

    private void runOne(SortingAlgorithm<University> algo, List<University> data, BenchmarkResult result) {
        algo.resetCounters();
        long start = System.nanoTime();
        algo.sort(data, comparator);
        long elapsed = System.nanoTime() - start;

        if (!isSorted(data, comparator)) {
            throw new IllegalStateException(algo.getName() + " failed to sort correctly!");
        }
        result.addRun(elapsed, algo.getComparisonCount(), algo.getSwapCount());
    }

    private boolean isSorted(List<University> data, Comparator<University> comparator) {
        Iterator<University> it = data.iterator();
        if (!it.hasNext()) return true;
        University prev = it.next();
        while (it.hasNext()) {
            University next = it.next();
            if (comparator.compare(prev, next) > 0) return false;
            prev = next;
        }
        return true;
    }

    private static String key(String algorithmName, String structureName) {
        return algorithmName + "|" + structureName;
    }

    public void writeReport(LinkedHashMap<String, BenchmarkResult> results, String csvPath, int trials) throws IOException {
        printConsoleReport(results, trials);

        try (PrintWriter out = new PrintWriter(new FileWriter(csvPath))) {
            out.println(BenchmarkResult.csvHeader());
            for (BenchmarkResult r : results.values()) {
                out.println(r.csvRow());
            }
        }
        System.out.println("\nFull results written to: " + csvPath);
    }

    /**
     * Prints a human-friendly summary. The CSV remains deliberately
     * comma-separated so it can still be opened directly in a spreadsheet.
     */
    private void printConsoleReport(LinkedHashMap<String, BenchmarkResult> results, int trials) {
        System.out.println();
        System.out.println("=== Benchmark Summary (" + trials + " randomized trial" + (trials == 1 ? "" : "s") + ") ===");

        System.out.println("\nTiming (milliseconds)");
        System.out.printf("%-23s %-12s %4s %11s %11s %11s %11s%n",
                "Algorithm", "Structure", "Runs", "Best", "Worst", "Mean", "Median");
        System.out.println("-".repeat(91));
        for (BenchmarkResult result : results.values()) {
            System.out.printf(Locale.US, "%-23s %-12s %4d %11.3f %11.3f %11.3f %11.3f%n",
                    result.algorithmName, result.structureName, result.runCount(),
                    result.bestTimeMs(), result.worstTimeMs(),
                    result.meanTimeMs(), result.medianTimeMs());
        }

        System.out.println("\nOperations (average values across all runs)");
        System.out.printf("%-23s %-12s %18s %18s %14s%n",
                "Algorithm", "Structure", "Best comparisons", "Mean comparisons", "Mean swaps");
        System.out.println("-".repeat(91));
        for (BenchmarkResult result : results.values()) {
            System.out.printf(Locale.US, "%-23s %-12s %,18d %,18.0f %,14.0f%n",
                    result.algorithmName, result.structureName, result.bestComparisons(),
                    result.meanComparisons(), result.meanSwaps());
        }

        BenchmarkResult fastest = results.values().stream()
                .min(Comparator.comparingDouble(BenchmarkResult::meanTimeMs))
                .orElseThrow();
        System.out.printf(Locale.US, "\nFastest measured combination: %s on %s (mean %.3f ms).%n",
                fastest.algorithmName, fastest.structureName, fastest.meanTimeMs());
    }
}
