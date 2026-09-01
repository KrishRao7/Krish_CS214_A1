package app;

import java.util.Comparator;

/**
 * The user-defined type this whole assignment sorts - one row of the
 * "World University Rankings 2023 - Cleaned" dataset. Implements
 * Comparable (natural order = by name, same as BY_NAME) to satisfy the
 * List<? extends Comparable> requirement, while still using explicit
 * Comparator<T> objects everywhere in the actual sort calls so the sort
 * key can be swapped without touching any algorithm code.
 */
public class University implements Comparable<University> {

    private final int rank;
    private final String name;
    private final String location;
    private final int numStudents;
    private final double studentsPerStaff;
    private final double internationalStudentPct;
    private final double femalePct;
    private final double overallScore;
    private final double teachingScore;
    private final double researchScore;
    private final double citationsScore;
    private final double industryIncomeScore;
    private final double internationalOutlookScore;

    public University(int rank, String name, String location, int numStudents,
                      double studentsPerStaff, double internationalStudentPct,
                      double femalePct, double overallScore, double teachingScore,
                      double researchScore, double citationsScore,
                      double industryIncomeScore, double internationalOutlookScore) {
        this.rank = rank;
        this.name = name;
        this.location = location;
        this.numStudents = numStudents;
        this.studentsPerStaff = studentsPerStaff;
        this.internationalStudentPct = internationalStudentPct;
        this.femalePct = femalePct;
        this.overallScore = overallScore;
        this.teachingScore = teachingScore;
        this.researchScore = researchScore;
        this.citationsScore = citationsScore;
        this.industryIncomeScore = industryIncomeScore;
        this.internationalOutlookScore = internationalOutlookScore;
    }

    public int getRank() { return rank; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public int getNumStudents() { return numStudents; }
    public double getStudentsPerStaff() { return studentsPerStaff; }
    public double getInternationalStudentPct() { return internationalStudentPct; }
    public double getFemalePct() { return femalePct; }
    public double getOverallScore() { return overallScore; }
    public double getTeachingScore() { return teachingScore; }
    public double getResearchScore() { return researchScore; }
    public double getCitationsScore() { return citationsScore; }
    public double getIndustryIncomeScore() { return industryIncomeScore; }
    public double getInternationalOutlookScore() { return internationalOutlookScore; }

    @Override
    public String toString() {
        return String.format("%-45s  #%-5d  %-20s score=%.1f", name, rank, location, overallScore);
    }

    @Override
    public int compareTo(University other) {
        return BY_NAME.compare(this, other);
    }

    // ---- comparators (pick the sort key here) ----

    /** The sort key actually used everywhere in this project. */
    public static final Comparator<University> BY_NAME =
            Comparator.comparing(University::getName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<University> BY_RANK =
            Comparator.comparingInt(University::getRank);

    public static final Comparator<University> BY_OVERALL_SCORE_DESC =
            (a, b) -> Double.compare(b.getOverallScore(), a.getOverallScore());
}