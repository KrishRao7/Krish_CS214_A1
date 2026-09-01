# CS214 Assignment I — Sorting Algorithm Comparison
### World University Rankings 2023 dataset

## Acknowledgment of AI use

Generative AI was used to assist with implementing the sorting algorithm
logic in `src/main/java/app/algorithms/` (Insertion, Bubble, Optimized
Bubble, Selection, Merge, Quick, and the Built-in sort wrapper), which
is the component the assignment brief explicitly permits AI for. All
other work — the `University` data model, CSV parsing/cleaning
(`io/CSVLoader.java`), the benchmarking and complexity-analysis harness
(`benchmark/`), the race visualizer and complexity chart (`race/`,
`chart/`), the console menu (`Main.java`), the empirical results, and
the written analysis below — was done without AI assistance.

## What's in here

Loads the 1,697-row `World_University_Rankings_2023-Cleaned.csv` file
into a user-defined `University` class, stores it in both an
`ArrayList` and a `LinkedList`, and sorts it (by **university name**)
with 7 algorithms:

- Insertion Sort
- Bubble Sort (plain, no early exit)
- Optimized Bubble Sort (early exit + shrinking pass range)
- Selection Sort
- Merge Sort
- Quick Sort
- Java's built-in `List.sort()`

Every algorithm is written once against `List<T>`, so it runs
unmodified whether it's handed an `ArrayList` or a `LinkedList` — that's
the polymorphism the assignment asks for, on top of every algorithm
being a `SortingAlgorithm<T>` itself.

Four things you can do from the console menu:

1. **Run once** — sorts one shuffled copy with all 7 algorithms on both
   structures, prints time + comparisons for each.
2. **Race** — all 7 algorithms sort the same shuffled data at the same
   time, using the standard `Runnable`/`Thread` pattern:
   ```java
   Runnable r = algorithm;           // every SortingAlgorithm implements Runnable
   Thread t = new Thread(r);
   t.start();
   ```
   `AbstractSortingAlgorithm implements SortingAlgorithm<T>, Runnable`
   directly (see `AbstractSortingAlgorithm.java`), and its `run()` method
   does the actual sorting — so the algorithm class itself is the
   `Runnable`, not a separate task/wrapper class. Animated as a car race
   (see below).
   The console prints a `[thread-name] started` / `finished` line per
   racer as proof the threads are genuinely running concurrently — the
   lines interleave rather than appearing one at a time in order.
3. **Benchmark** — 30 randomized trials per algorithm/structure, then
   best / worst / mean / median for time and comparisons.
4. **Complexity plot** — feeds every algorithm a worst-case (reverse
   sorted) input at growing sizes and graphs size vs. time, so the
   O(n²) vs O(n log n) shapes actually show up as curves. You choose the
   input sizes (`n`) yourself at the prompt (comma-separated, e.g.
   `100,500,1000,5000` — sizes larger than the 1,697-row dataset are
   fine, the source rows are cycled to pad it out), or leave it blank
   for the default sizes.

## Why university name and not rank

Rank is basically a pre-sorted column (rank 1, 2, 3...), so sorting by
it barely exercises the algorithms — a nearly-best-case input every
time. Sorting by name gives genuinely unordered string data, which is
a fairer test and is also just "a user-defined class field," which is
what's actually asked for.

## The race

`RaceVisualizer` + `RaceTrackPanel` draw an actual track: one lane per
algorithm, a little car per lane, and a checkered finish line. No
charting library — it's all just `Graphics2D` rectangles, ovals and
lines. A car's position is based on how many comparisons that
algorithm has made so far versus a rough estimate of how many it'll
need in total for that input size, so the O(n²) algorithms visibly
crawl next to the O(n log n) ones — that's really the point of racing
them side by side.

Each racer gets its own algorithm object and its own copy of the data,
so nothing is shared between the sorting threads.

**Note on graphics.** The assignment suggests a third-party graphics
library or Matlab for the race. We drew the track and the complexity
chart directly with `java.awt.Graphics2D` (part of the JDK) instead,
so the whole project builds and runs offline with nothing beyond a
JDK — no dependency resolution, no version conflicts, no risk of a
library not being available on the marker's machine. If a genuine
third-party library is required rather than just "some graphics
library," `chart/ComplexityChartPanel.java` is the one component
that could be swapped for JFreeChart/XChart with the least rework,
since the race track's checkered-flag/car visual is closer to custom
drawing than a standard chart type anyway.

## Setup (VS Code)

You need a JDK (17+) and the "Extension Pack for Java" from Microsoft.

1. Open the `CS214_A1` folder in VS Code (`File → Open Folder...`).
   The Java extension will pick up `pom.xml` and load it as a Maven
   project automatically — check the bottom status bar for "Java: Ready".
2. There are **no external dependencies** to download — everything is
   plain Swing/AWT, so this works offline once you have a JDK.
3. Open `src/main/java/app/Main.java` and click **Run** above the
   `main` method (or press `F5`).
4. **Working directory matters** — the app looks for
   `../data/World_University_Rankings_2023-Cleaned.csv` relative to
   wherever it's run from. VS Code's Java "Run" button uses the
   workspace folder by default, which is correct here. If you get a
   `FileNotFoundException`, check `.vscode/launch.json` and make sure
   there's no `cwd` override pointing somewhere else.

Command line, if you'd rather:
```
mvn compile exec:java
```
or build and run a jar:
```
mvn package
java -jar target/CS214_A1.jar
```

## Project layout

```
CS214_A1/
├── pom.xml
├── data/
│   └── World_University_Rankings_2023-Cleaned.csv
├── results/                          created on first run
│   ├── benchmark_results.csv
│   └── complexity_results.csv
└── src/main/java/app/
    ├── Main.java                     console menu
    ├── University.java               the sorted data type
    ├── io/CSVLoader.java             CSV parsing
    ├── algorithms/
    │   ├── SortingAlgorithm.java     shared interface
    │   ├── AbstractSortingAlgorithm.java   comparison/swap counters
    │   ├── AlgorithmCatalog.java     builds a fresh set of all 7
    │   ├── InsertionSort.java
    │   ├── BubbleSort.java
    │   ├── OptimizedBubbleSort.java
    │   ├── SelectionSort.java
    │   ├── MergeSort.java
    │   ├── QuickSort.java
    │   └── BuiltInSort.java
    ├── race/
    │   ├── RaceVisualizer.java       threads + race window
    │   └── RaceTrackPanel.java       the actual track drawing
    ├── benchmark/
    │   ├── BenchmarkRunner.java      30-trial empirical test
    │   ├── BenchmarkResult.java      best/worst/mean/median
    │   ├── ComplexityAnalyzer.java   worst-case growth test
    │   └── ComplexityRecord.java
    └── chart/
        └── ComplexityChartPanel.java   growth curve drawing
```

## Notes for the write-up

**Why 30 runs?** A single run can be thrown off by JIT warm-up, GC
pauses, or whatever else the OS is doing at that moment. 30 randomized
trials smooths that noise out and gives a real mean/median instead of
one lucky (or unlucky) number.

**Why does data order matter?** Insertion Sort and the optimized
bubble sort are both close to O(n) on data that's already mostly
sorted, and close to O(n²) on reverse-sorted data. Plain Bubble Sort,
Selection Sort, Merge Sort and Quick Sort (as implemented here, with a
fixed pivot rather than a random one) don't get that same benefit —
Quick Sort in particular hits its worst case exactly on sorted/reverse
sorted input, which the complexity analysis option deliberately tests.

**ArrayList vs LinkedList.** Insertion Sort, both Bubble Sorts, and
Selection Sort all use `list.get(i)` / `list.set(i, v)`, which is O(1)
on ArrayList but O(n) on LinkedList — so an O(n²) algorithm becomes
effectively O(n³) on a LinkedList. Merge Sort avoids this by copying
into an ArrayList buffer internally and only writing the final result
back through an iterator, so it doesn't take the same hit. This shows
up clearly in the benchmark and complexity results, and it's worth
running the complexity plot on a smaller size range if you're testing
on LinkedList — the O(n³) combinations get slow fast past a few hundred
elements.

**Which combination wins overall?** Java's built-in sort (TimSort) on
an ArrayList is consistently fastest at real dataset sizes, since it's
a well-tuned adaptive merge sort with none of the interpreter overhead
our hand-written versions have. Quick Sort and Merge Sort on ArrayList
are close behind. Insertion/Bubble/Selection on LinkedList is reliably
the worst combination once the dataset gets past a couple hundred rows.
