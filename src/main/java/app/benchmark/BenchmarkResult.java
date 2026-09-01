package app.benchmark;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the raw measurements from repeated runs of one (algorithm,
 * structure) pair and works out best/worst/mean/median from them - the
 * stats the assignment asks us to report after the 30 randomized runs.
 */
public class BenchmarkResult {

    public final String algorithmName;
    public final String structureName;

    private final List<Long> timesNanos = new ArrayList<>();
    private final List<Long> comparisonCounts = new ArrayList<>();
    private final List<Long> swapCounts = new ArrayList<>();

    public BenchmarkResult(String algorithmName, String structureName) {
        this.algorithmName = algorithmName;
        this.structureName = structureName;
    }

    public void addRun(long timeNanos, long comparisons, long swaps) {
        timesNanos.add(timeNanos);
        comparisonCounts.add(comparisons);
        swapCounts.add(swaps);
    }

    public int runCount() {
        return timesNanos.size();
    }

    public double bestTimeMs()   { return sorted(timesNanos).get(0) / 1_000_000.0; }
    public double worstTimeMs()  { return sorted(timesNanos).get(timesNanos.size() - 1) / 1_000_000.0; }
    public double meanTimeMs()   { return mean(timesNanos) / 1_000_000.0; }
    public double medianTimeMs() { return median(timesNanos) / 1_000_000.0; }

    public long bestComparisons()     { return sorted(comparisonCounts).get(0); }
    public long worstComparisons()    { return sorted(comparisonCounts).get(comparisonCounts.size() - 1); }
    public double meanComparisons()   { return mean(comparisonCounts); }
    public double medianComparisons() { return median(comparisonCounts); }

    public double meanSwaps() { return mean(swapCounts); }

    private static List<Long> sorted(List<Long> values) {
        List<Long> copy = new ArrayList<>(values);
        Collections.sort(copy);
        return copy;
    }

    private static double mean(List<Long> values) {
        long total = 0;
        for (long v : values) total += v;
        return values.isEmpty() ? 0.0 : (double) total / values.size();
    }

    private static double median(List<Long> values) {
        List<Long> s = sorted(values);
        int n = s.size();
        if (n == 0) return 0.0;
        if (n % 2 == 1) return s.get(n / 2);
        return (s.get(n / 2 - 1) + s.get(n / 2)) / 2.0;
    }

    public String csvRow() {
        return String.format("%s,%s,%d,%.4f,%.4f,%.4f,%.4f,%.1f,%.1f,%.1f",
                algorithmName, structureName, runCount(),
                bestTimeMs(), worstTimeMs(), meanTimeMs(), medianTimeMs(),
                (double) bestComparisons(), meanComparisons(), meanSwaps());
    }

    public static String csvHeader() {
        return "Algorithm,Structure,Runs,BestTimeMs,WorstTimeMs,MeanTimeMs,MedianTimeMs,BestComparisons,MeanComparisons,MeanSwaps";
    }

    @Override
    public String toString() {
        return String.format("%-22s %-12s | best=%.3fms worst=%.3fms mean=%.3fms median=%.3fms | meanComparisons=%.0f",
                algorithmName, structureName, bestTimeMs(), worstTimeMs(), meanTimeMs(), medianTimeMs(), meanComparisons());
    }
}
