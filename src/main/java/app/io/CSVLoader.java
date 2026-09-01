package app.io;

import app.University;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Reads the university rankings CSV into University objects. Can hand
 * the result back as either an ArrayList or a LinkedList - both share
 * the List<University> interface the algorithms are written against.
 *
 * The raw file has a few messy spots that get cleaned up here:
 *   - some fields (name, student count) are quoted because they contain
 *     commas, so a plain split(",") would break -> using a small
 *     quote-aware line parser instead
 *   - "OverAll Score" is one number for most rows but a range like
 *     "10.4-18.3" for the rest -> using the midpoint
 *   - "Female:Male Ratio" shows up as "48:52:00", "36 : 64", or a raw
 *     decimal depending on the row -> all normalized into one
 *     percentage-female value
 *   - "Location" is blank on a bunch of the lower-ranked rows -> stored
 *     as "Unknown" so nothing downstream has to null-check it
 */
public final class CSVLoader {

    private CSVLoader() { }

    public static List<University> loadAsArrayList(String path) throws IOException {
        return new ArrayList<>(parse(path));
    }

    public static List<University> loadAsLinkedList(String path) throws IOException {
        return new LinkedList<>(parse(path));
    }

    private static List<University> parse(String path) throws IOException {
        List<University> universities = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine(); // header row, not needed
            if (line == null) {
                return universities;
            }
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] cols = splitCsvLine(line);
                if (cols.length < 13) {
                    System.err.println("Skipping malformed row " + lineNumber);
                    continue;
                }
                try {
                    universities.add(toUniversity(cols));
                } catch (NumberFormatException nfe) {
                    System.err.println("Skipping unparsable row " + lineNumber + ": " + nfe.getMessage());
                }
            }
        }
        return universities;
    }

    private static University toUniversity(String[] c) {
        int rank = Integer.parseInt(c[0].trim());
        String name = c[1].trim();
        String location = c[2].trim().isEmpty() ? "Unknown" : c[2].trim();
        int numStudents = (int) Math.round(parseThousands(c[3]));
        double studentsPerStaff = parseDoubleSafe(c[4]);
        double internationalStudentPct = parsePercent(c[5]);
        double femalePct = parseFemalePct(c[6]);
        double overallScore = parsePossibleRange(c[7]);
        double teachingScore = parseDoubleSafe(c[8]);
        double researchScore = parseDoubleSafe(c[9]);
        double citationsScore = parseDoubleSafe(c[10]);
        double industryIncomeScore = parseDoubleSafe(c[11]);
        double internationalOutlookScore = parseDoubleSafe(c[12]);

        return new University(rank, name, location, numStudents, studentsPerStaff,
                internationalStudentPct, femalePct, overallScore, teachingScore,
                researchScore, citationsScore, industryIncomeScore, internationalOutlookScore);
    }

    // "20,965" -> 20965.0
    private static double parseThousands(String raw) {
        String cleaned = raw.trim().replace(",", "").replace("\"", "");
        return parseDoubleSafe(cleaned);
    }

    // "42%" -> 42.0
    private static double parsePercent(String raw) {
        String cleaned = raw.trim().replace("%", "");
        return parseDoubleSafe(cleaned);
    }

    // "96.4" -> 96.4   |   "10.4-18.3" -> 14.35 (midpoint)
    private static double parsePossibleRange(String raw) {
        String cleaned = raw.trim().replace('\u2013', '-'); // normalize en-dash
        int dash = cleaned.indexOf('-', 1); // skip a leading '-' for negatives
        if (dash > 0) {
            double lo = parseDoubleSafe(cleaned.substring(0, dash));
            double hi = parseDoubleSafe(cleaned.substring(dash + 1));
            return (lo + hi) / 2.0;
        }
        return parseDoubleSafe(cleaned);
    }

    // handles "48:52:00", "36 : 64", and bare decimals like "0.9708"
    private static double parseFemalePct(String raw) {
        String cleaned = raw.trim();
        if (cleaned.isEmpty()) {
            return 50.0;
        }
        String[] parts = cleaned.split(":");
        if (parts.length >= 2) {
            Double f = tryParseDouble(parts[0]);
            Double m = tryParseDouble(parts[1]);
            if (f != null && m != null && (f + m) > 0) {
                return (f / (f + m)) * 100.0;
            }
        }
        Double v = tryParseDouble(cleaned);
        if (v != null) {
            return v <= 1.0 ? v * 100.0 : v;
        }
        return 50.0;
    }

    private static double parseDoubleSafe(String raw) {
        Double v = tryParseDouble(raw);
        return v == null ? 0.0 : v;
    }

    private static Double tryParseDouble(String raw) {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // small quote-aware splitter so fields like "University of the Andes, Venezuela"
    // don't get split on their internal comma
    private static String[] splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
