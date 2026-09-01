package app.benchmark;

import app.University;
import app.algorithms.AlgorithmCatalog;
import app.algorithms.SortingAlgorithm;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.function.Function;

/**
 * Feeds every algorithm a worst-case input (strictly descending, so it's
 * the exact opposite of the ascending sort order we want) at a range of
 * sizes, and records how the time and comparison count grow. That growth
 * shape is what gets plotted afterward to show O(n^2) vs O(n log n)
 * visually instead of just listing numbers.
 *
 * Sizes bigger than the dataset itself are made by cycling back through
 * the source rows - only the count matters for a growth curve, not which
 * specific universities end up in it.
 */
public class ComplexityAnalyzer {

    private final List<University> sourceData;
    private final Comparator<University> comparator;
    private final int repsPerSize;

    public ComplexityAnalyzer(List<University> sourceData, Comparator<University> comparator, int repsPerSize) {
        this.sourceData = sourceData;
        this.comparator = comparator;
        this.repsPerSize = repsPerSize;
    }

    public List<ComplexityRecord> run(int[] sizes) {
        List<ComplexityRecord> records = new ArrayList<>();

        for (int size : sizes) {
            List<University> worstCase = buildWorstCase(size);
            for (SortingAlgorithm<University> algo : AlgorithmCatalog.newSet()) {
                measure(algo, worstCase, "ArrayList", size, records, ArrayList::new);
                measure(algo, worstCase, "LinkedList", size, records, LinkedList::new);
            }
            System.out.println("Complexity analysis: size " + size + " done.");
        }
        return records;
    }

    private void measure(SortingAlgorithm<University> algo, List<University> worstCase, String structureName,
                          int size, List<ComplexityRecord> records, Function<List<University>, List<University>> factory) {
        double totalMs = 0;
        double totalComparisons = 0;
        for (int r = 0; r < repsPerSize; r++) {
            List<University> data = factory.apply(worstCase);
            algo.resetCounters();
            long start = System.nanoTime();
            algo.sort(data, comparator);
            long elapsed = System.nanoTime() - start;
            totalMs += elapsed / 1_000_000.0;
            totalComparisons += algo.getComparisonCount();
        }
        records.add(new ComplexityRecord(size, algo.getName(), structureName,
                totalMs / repsPerSize, totalComparisons / repsPerSize));
    }

    private List<University> buildWorstCase(int n) {
        List<University> pool = new ArrayList<>(n);
        int sourceSize = sourceData.size();
        for (int i = 0; i < n; i++) {
            pool.add(sourceData.get(i % sourceSize));
        }
        pool.sort(comparator);
        Collections.reverse(pool);
        return pool;
    }

    /**
     * Gives the user an evidence-based reading of the curve data in addition
     * to the graph. It compares how stable the measured comparison counts are
     * after normalising them by n log n and by n squared; the more stable
     * normalisation is the better fit for the observed growth trend.
     */
    public void printObservedGrowthSummary(List<ComplexityRecord> records) {
        Map<String, List<ComplexityRecord>> groups = new LinkedHashMap<>();
        for (ComplexityRecord record : records) {
            String key = record.algorithmName + " on " + record.structureName;
            groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(record);
        }

        System.out.println("\nObserved growth trend (from the plotted comparison data)");
        for (Map.Entry<String, List<ComplexityRecord>> entry : groups.entrySet()) {
            List<ComplexityRecord> points = entry.getValue();
            if (points.size() < 2) {
                System.out.println("  " + entry.getKey() + ": need at least two input sizes to infer a trend.");
                continue;
            }
            double nLogNVariation = coefficientOfVariation(points, false);
            double quadraticVariation = coefficientOfVariation(points, true);
            String trend = quadraticVariation < nLogNVariation ? "closer to O(n^2)" : "closer to O(n log n)";
            System.out.println("  " + entry.getKey() + ": " + trend + ".");
        }
    }

    private static double coefficientOfVariation(List<ComplexityRecord> points, boolean quadratic) {
        double[] normalised = new double[points.size()];
        double mean = 0.0;
        for (int i = 0; i < points.size(); i++) {
            double n = points.get(i).size;
            double divisor = quadratic ? n * n : n * (Math.log(n) / Math.log(2));
            normalised[i] = points.get(i).avgComparisons / Math.max(1.0, divisor);
            mean += normalised[i];
        }
        mean /= normalised.length;
        if (mean == 0.0) return Double.POSITIVE_INFINITY;

        double squaredDifferenceTotal = 0.0;
        for (double value : normalised) {
            double difference = value - mean;
            squaredDifferenceTotal += difference * difference;
        }
        return Math.sqrt(squaredDifferenceTotal / normalised.length) / mean;
    }

    public void writeReport(List<ComplexityRecord> records, String csvPath) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(csvPath))) {
            out.println(ComplexityRecord.csvHeader());
            for (ComplexityRecord r : records) {
                out.println(r.csvRow());
            }
        }
        System.out.println("Complexity results written to: " + csvPath);
    }
}
