package app.race;

import app.University;
import app.algorithms.AlgorithmCatalog;
import app.algorithms.SortingAlgorithm;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.util.List;
import java.util.*;

/**
 * Task 2 of the assignment - race all 7 algorithms against each other at
 * the same time. Each algorithm gets its own thread and its own shuffled
 * copy of the dataset, all started together, and a little "car" per
 * algorithm crawls across a track panel as it works. Position on the
 * track is driven by how many comparisons the algorithm has made so far
 * against a rough estimate of how many it'll need in total - which
 * means the O(n^2) algorithms visibly crawl compared to the O(n log n)
 * ones, which is really the whole point of the exercise.
 *
 * Everything here is plain Swing/AWT painting (no charting library) -
 * see RaceTrackPanel for the actual drawing.
 */
public class RaceVisualizer extends JFrame {

    private final List<Racer> racers = new ArrayList<>();
    private final List<Racer> finishOrder = Collections.synchronizedList(new ArrayList<>());
    private final RaceTrackPanel trackPanel;
    private final JTextArea leaderboard = new JTextArea(9, 44);
    private final Timer refreshTimer;

    public RaceVisualizer(List<University> sourceData, Comparator<University> comparator, String structureName) {
        super("CS214 Sorting Algorithm Race - " + structureName + " - University Rankings Dataset");

        List<University> shuffledOrder = new ArrayList<>(sourceData);
        Collections.shuffle(shuffledOrder, new Random());
        int n = shuffledOrder.size();

        List<SortingAlgorithm<University>> algorithms = AlgorithmCatalog.newSet();
        for (SortingAlgorithm<University> algo : algorithms) {
            racers.add(new Racer(algo.getName(), estimateWork(algo.getName(), n)));
        }

        trackPanel = new RaceTrackPanel(racers);
        // sizing is handled by RaceTrackPanel.getPreferredSize() now, based
        // on its name/track/status column widths - don't override it here

        leaderboard.setEditable(false);
        leaderboard.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        leaderboard.setText("Race in progress on " + structureName + " ...\n");

        setLayout(new BorderLayout());
        add(new JScrollPane(trackPanel), BorderLayout.CENTER);
        add(new JScrollPane(leaderboard), BorderLayout.SOUTH);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        refreshTimer = new Timer(40, e -> tick());

        // fresh algorithm instance + fresh data copy per racer thread,
        // so nothing gets shared between threads while sorting
        for (int i = 0; i < racers.size(); i++) {
            List<University> data = structureName.equals("LinkedList")
                    ? new LinkedList<>(shuffledOrder)
                    : new ArrayList<>(shuffledOrder);
            launch(racers.get(i), algorithms.get(i), data, comparator);
        }
    }

    /**
     * Rough estimate of how many comparisons an algorithm needs for a
     * list of size n, just so we have a denominator to turn "comparisons
     * so far" into a 0-1 progress fraction for the car's position. It
     * doesn't need to be exact - the algorithm still finishes based on
     * actually being done, this only controls how it looks while running.
     */
    private static long estimateWork(String algorithmName, int n) {
        boolean quadratic = algorithmName.contains("Insertion")
                || (algorithmName.contains("Bubble"))
                || algorithmName.contains("Selection");
        if (quadratic) {
            return Math.max(1L, (long) n * (n - 1) / 2);
        }
        double log2n = Math.max(1.0, Math.log(n) / Math.log(2));
        return Math.max(1L, (long) Math.round(n * log2n));
    }

    /**
     * SortingAlgorithm implements Runnable (see AbstractSortingAlgorithm),
     * so no separate task/wrapper class is needed.
     */
    private void launch(Racer racer, SortingAlgorithm<University> algo, List<University> data,
                        Comparator<University> comparator) {
        racer.algorithm = algo;
        algo.prepare(data, comparator);

        Runnable r = algo;
        Thread t = new Thread(r, racer.name);
        t.setDaemon(true);
        racer.thread = t;
    }

    public void startRace() {
        setVisible(true);
        refreshTimer.start();
        long raceStart = System.nanoTime();
        for (Racer r : racers) {
            r.startNanos = raceStart;
        }
        System.out.println();
        System.out.println("Starting " + racers.size() + " racer threads concurrently"
                + " (each algorithm object is its own Runnable - see the interleaved"
                + " [started]/[finished] lines below as proof they run in parallel):");
        for (Racer r : racers) {
            r.thread.start();
        }
        new Thread(() -> {
            for (Racer r : racers) {
                try {
                    r.thread.join();
                } catch (InterruptedException ignored) {
                }
            }
            SwingUtilities.invokeLater(() -> {
                tick();
                refreshTimer.stop();
                showFinalLeaderboard();
            });
        }, "race-watcher").start();
    }

    /**
     * Polled every 40ms by the Swing timer. Detects each racer's
     * algorithm flipping isDone() to true (set on the racer's own worker
     * thread inside AbstractSortingAlgorithm.run()) and records the
     * finish moment the first time that's observed, so the leaderboard
     * and the car positions both stay accurate without any callback
     * class from the worker thread back into this one.
     */
    private void tick() {
        for (Racer r : racers) {
            if (!r.finished && r.algorithm.isDone()) {
                r.finished = true;
                r.finishNanos = System.nanoTime();
                finishOrder.add(r);
            }
            r.progress = r.finished
                    ? 1.0
                    : Math.min(0.98, r.algorithm.getComparisonCount() / (double) r.estimatedWork);
        }
        trackPanel.repaint();

        if (!finishOrder.isEmpty()) {
            leaderboard.setText(buildLeaderboardText("Finished so far:"));
        }
    }

    private void showFinalLeaderboard() {
        leaderboard.setText(buildLeaderboardText("RACE FINISHED - final ranking:"));
        leaderboard.setCaretPosition(0);
    }

    private String buildLeaderboardText(String header) {
        List<Racer> snapshot;
        synchronized (finishOrder) {
            snapshot = new ArrayList<>(finishOrder);
        }
        StringBuilder sb = new StringBuilder(header).append('\n');
        for (int i = 0; i < snapshot.size(); i++) {
            Racer r = snapshot.get(i);
            sb.append(String.format("  #%d  %-24s %8.3f ms  (%,d comparisons)%n",
                    i + 1, r.name, r.elapsedMs(), r.algorithm.getComparisonCount()));
        }
        return sb.toString();
    }

    /** One car's state - shared between its worker thread and the Swing/EDT thread. */
    static class Racer {
        final String name;
        final long estimatedWork;
        volatile SortingAlgorithm<University> algorithm;
        volatile Thread thread;
        volatile long startNanos;
        volatile long finishNanos;
        volatile boolean finished = false;
        volatile double progress = 0.0;

        Racer(String name, long estimatedWork) {
            this.name = name;
            this.estimatedWork = estimatedWork;
        }

        double elapsedMs() {
            long endPoint = finished ? finishNanos : System.nanoTime();
            return (endPoint - startNanos) / 1_000_000.0;
        }
    }
}