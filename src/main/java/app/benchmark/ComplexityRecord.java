package app.benchmark;

/** One (input size, algorithm, structure) measurement for the growth chart. */
public class ComplexityRecord {
    public final int size;
    public final String algorithmName;
    public final String structureName;
    public final double avgTimeMs;
    public final double avgComparisons;

    public ComplexityRecord(int size, String algorithmName, String structureName,
                             double avgTimeMs, double avgComparisons) {
        this.size = size;
        this.algorithmName = algorithmName;
        this.structureName = structureName;
        this.avgTimeMs = avgTimeMs;
        this.avgComparisons = avgComparisons;
    }

    public String csvRow() {
        return String.format("%d,%s,%s,%.4f,%.1f", size, algorithmName, structureName, avgTimeMs, avgComparisons);
    }

    public static String csvHeader() {
        return "Size,Algorithm,Structure,AvgTimeMs,AvgComparisons";
    }
}
