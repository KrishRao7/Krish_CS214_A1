package app;

import app.algorithms.AlgorithmCatalog;
import app.algorithms.SortingAlgorithm;
import app.benchmark.BenchmarkRunner;
import app.benchmark.BenchmarkResult;
import app.benchmark.ComplexityAnalyzer;
import app.benchmark.ComplexityRecord;
import app.chart.ComplexityChartPanel;
import app.io.CSVLoader;
import app.race.RaceVisualizer;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * CS214 Assignment I - console menu entry point.
 *
 * Run this with the project root as the working directory (in VS Code
 * that's just the folder you opened), so the default CSV path below
 * resolves correctly.
 *
 * The sort key used everywhere in this project is the university name
 * (University.BY_NAME) - see README for why.
 */
public class Main {

    private static final String DEFAULT_CSV_PATH = "data/World_University_Rankings_2023-Cleaned.csv";
    private static final String BENCHMARK_CSV_OUT = "results/benchmark_results.csv";
    private static final String COMPLEXITY_CSV_OUT = "results/complexity_results.csv";
    private static final Comparator<University> SORT_KEY = University.BY_NAME;
    private static final int RACE_DEMO_SIZE = 400;

    private static List<University> dataset;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        new File("results").mkdirs();

        System.out.println("=================================================");
        System.out.println(" CS214: Design & Analysis of Algorithms - Assignment I");
        System.out.println(" Sorting algorithm comparison on the World University");
        System.out.println(" Rankings 2023 dataset (sorted by university name)");
        System.out.println("=================================================");

        if (!autoLoadDataset()) {
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int option;
            try {
                option = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            try {
                switch (option) {
                    case 1 -> runAllAlgorithmsOnce();
                    case 2 -> runRace(scanner);
                    case 3 -> runBenchmark(scanner);
                    case 4 -> runComplexityAnalysis(scanner);
                    case 5 -> running = false;
                    default -> System.out.println("Invalid choice. Please select a valid option.");
                }
            } catch (Exception e) {
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }

        System.out.println("Quitting the program...");
        scanner.close();
    }

    private static boolean autoLoadDataset() {
        try {
            long start = System.nanoTime();
            dataset = CSVLoader.loadAsArrayList(DEFAULT_CSV_PATH);
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            System.out.println("Loaded " + dataset.size() + " universities from " + DEFAULT_CSV_PATH
                    + " in " + elapsedMs + " ms.");
            return true;
        } catch (IOException e) {
            System.out.println("Could not read " + DEFAULT_CSV_PATH + ": " + e.getMessage());
            System.out.println("Current working directory: " + System.getProperty("user.dir"));
            System.out.println("Make sure you're running from the project root (see README).");
            return false;
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Please choose an option:");
        System.out.println("1. Run all 7 algorithms once, on ArrayList and LinkedList");
        System.out.println("2. Race all 7 algorithms against each other (car race window)");
        System.out.println("3. Run each algorithm 30 times and show best/worst/mean/median");
        System.out.println("4. Plot worst-case time complexity (growth curve, custom n values)");
        System.out.println("5. Quit the program");
        System.out.print("Choice: ");
    }

    /**
     * Sorts one shuffled copy of the dataset with every algorithm on both
     * ArrayList and LinkedList, prints the time each combination took,
     * and double-checks the result actually ended up sorted.
     */
    private static void runAllAlgorithmsOnce() {
        List<University> shuffledOrder = new ArrayList<>(dataset);
        Collections.shuffle(shuffledOrder, new Random());

        System.out.println();
        System.out.printf("%-24s %-12s %10s %14s%n", "Algorithm", "Structure", "Time (ms)", "Comparisons");
        System.out.println("-".repeat(64));

        for (SortingAlgorithm<University> algo : AlgorithmCatalog.newSet()) {
            runOnceAndPrint(algo, new ArrayList<>(shuffledOrder), "ArrayList");
        }
        for (SortingAlgorithm<University> algo : AlgorithmCatalog.newSet()) {
            runOnceAndPrint(algo, new LinkedList<>(shuffledOrder), "LinkedList");
        }
    }

    private static void runOnceAndPrint(SortingAlgorithm<University> algo, List<University> data, String structureName) {
        long start = System.nanoTime();
        algo.sort(data, SORT_KEY);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        String status = isSorted(data) ? "" : "  [NOT SORTED - BUG]";
        System.out.printf("%-24s %-12s %10d %14d%s%n",
                algo.getName(), structureName, elapsedMs, algo.getComparisonCount(), status);
    }

    private static boolean isSorted(List<University> data) {
        Iterator<University> it = data.iterator();
        if (!it.hasNext()) return true;
        University prev = it.next();
        while (it.hasNext()) {
            University next = it.next();
            if (SORT_KEY.compare(prev, next) > 0) return false;
            prev = next;
        }
        return true;
    }

    private static void runRace(Scanner scanner) {
        System.out.print("Race on ArrayList or LinkedList? [A/l]: ");
        String structureChoice = scanner.nextLine().trim().toLowerCase();
        String structureName = structureChoice.equals("l") ? "LinkedList" : "ArrayList";

        List<University> raceData = dataset;
        if (dataset.size() > RACE_DEMO_SIZE) {
            System.out.println("The race uses a limited random sample by default so all algorithms finish visibly.");
            System.out.print("Race the full dataset (F) or the " + RACE_DEMO_SIZE + "-university demo sample (D)? [d/F]: ");
            String sizeChoice = scanner.nextLine().trim().toLowerCase();
            if (!sizeChoice.equals("f")) {
                List<University> sample = new ArrayList<>(dataset);
                Collections.shuffle(sample, new Random());
                raceData = new ArrayList<>(sample.subList(0, RACE_DEMO_SIZE));
            }
        }

        RaceVisualizer visualizer = new RaceVisualizer(raceData, SORT_KEY, structureName);
        visualizer.startRace();
    }

    private static void runBenchmark(Scanner scanner) throws IOException {
        System.out.print("Number of randomized trials per algorithm [30]: ");
        String raw = scanner.nextLine().trim();
        int trials = raw.isEmpty() ? 30 : Integer.parseInt(raw);
        if (trials <= 0) {
            System.out.println("Trials must be positive. Using 30 trials.");
            trials = 30;
        }

        BenchmarkRunner runner = new BenchmarkRunner(dataset, SORT_KEY);
        LinkedHashMap<String, BenchmarkResult> results = runner.runAll(trials);
        runner.writeReport(results, BENCHMARK_CSV_OUT, trials);
    }

    private static void runComplexityAnalysis(Scanner scanner) throws IOException {
        int[] sizes = promptForSizes(scanner);
        int reps = promptForReps(scanner);

        System.out.println("Running worst-case (strictly descending input) growth analysis for n = "
                + Arrays.toString(sizes) + " ...");
        System.out.println("This can take a while at the larger sizes, especially on LinkedList.");
        ComplexityAnalyzer analyzer = new ComplexityAnalyzer(dataset, SORT_KEY, reps);
        List<ComplexityRecord> records = analyzer.run(sizes);
        analyzer.printObservedGrowthSummary(records);
        analyzer.writeReport(records, COMPLEXITY_CSV_OUT);

        System.out.print("Open the growth-curve chart now? [Y/n]: ");
        String choice = scanner.nextLine().trim().toLowerCase();
        if (!choice.equals("n")) {
            ComplexityChartPanel.showInFrame(records);
        }
    }

    /**
     * Lets the user pick the input sizes (the "n" values) the worst-case
     * complexity test runs at, instead of only the fixed default sizes.
     * Sizes bigger than the dataset are fine - ComplexityAnalyzer cycles
     * back through the source rows to build the padded worst-case input.
     */
    private static int[] promptForSizes(Scanner scanner) {
        int[] defaultSizes = {50, 100, 200, 400, 800, 1200, 1697};
        System.out.println();
        System.out.println("Choose the input sizes (n) to test, comma-separated (e.g. 100,500,1000,5000).");
        System.out.println("Leave blank for the default sizes: " + Arrays.toString(defaultSizes));
        System.out.print("Sizes: ");
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return defaultSizes;
        }

        List<Integer> parsed = new ArrayList<>();
        for (String token : raw.split(",")) {
            token = token.trim();
            if (token.isEmpty()) continue;
            try {
                int n = Integer.parseInt(token);
                if (n <= 0) {
                    System.out.println("Skipping " + n + " - sizes must be positive.");
                    continue;
                }
                parsed.add(n);
            } catch (NumberFormatException e) {
                System.out.println("Skipping \"" + token + "\" - not a valid whole number.");
            }
        }
        if (parsed.isEmpty()) {
            System.out.println("No valid sizes entered, falling back to the default sizes.");
            return defaultSizes;
        }
        Collections.sort(parsed);
        int[] sizes = new int[parsed.size()];
        for (int i = 0; i < parsed.size(); i++) sizes[i] = parsed.get(i);
        return sizes;
    }

    private static int promptForReps(Scanner scanner) {
        System.out.print("Repetitions to average per size [3]: ");
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return 3;
        }
        try {
            int reps = Integer.parseInt(raw);
            if (reps <= 0) {
                System.out.println("Reps must be positive, using 3.");
                return 3;
            }
            return reps;
        } catch (NumberFormatException e) {
            System.out.println("Not a valid number, using 3.");
            return 3;
        }
    }
}
