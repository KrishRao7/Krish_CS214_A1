package app.chart;

import app.benchmark.ComplexityRecord;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.*;

/**
 * Task 4 - plots input size vs. average time for every algorithm/
 * structure combination so the O(n^2) vs O(n log n) growth shapes are
 * visible side by side rather than just numbers in a CSV. Drawn by hand
 * with Graphics2D instead of pulling in a charting library, since it's
 * really just a set of connected line segments on a couple of axes.
 */
public final class ComplexityChartPanel {

    private static final Color[] PALETTE = {
            new Color(0x1f77b4), new Color(0x2ca02c), new Color(0xff7f0e), new Color(0xd62728),
            new Color(0x9467bd), new Color(0x8c564b), new Color(0xe377c2), new Color(0x17becf),
            new Color(0x393b79), new Color(0x637939), new Color(0x8c6d31), new Color(0x843c39),
            new Color(0x7b4173), new Color(0x3182bd)
    };

    private ComplexityChartPanel() { }

    public static void showInFrame(List<ComplexityRecord> records) {
        LinkedHashMap<String, List<ComplexityRecord>> bySeries = new LinkedHashMap<>();
        for (ComplexityRecord r : records) {
            String key = r.algorithmName + " (" + r.structureName + ")";
            bySeries.computeIfAbsent(key, k -> new ArrayList<>()).add(r);
        }

        LineChartPanel chartPanel = new LineChartPanel(bySeries, PALETTE);
        chartPanel.setPreferredSize(new Dimension(1000, 650));

        JFrame frame = new JFrame("CS214 - Worst-Case Time Complexity (Size vs. Time)");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(chartPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** The panel that actually draws the axes, gridlines, legend and lines. */
    private static class LineChartPanel extends JPanel {
        private final LinkedHashMap<String, List<ComplexityRecord>> series;
        private final Color[] palette;
        private final int maxSize;
        private final double maxTimeMs;

        LineChartPanel(LinkedHashMap<String, List<ComplexityRecord>> series, Color[] palette) {
            this.series = series;
            this.palette = palette;
            int sizeMax = 1;
            double timeMax = 1.0;
            for (List<ComplexityRecord> line : series.values()) {
                for (ComplexityRecord r : line) {
                    sizeMax = Math.max(sizeMax, r.size);
                    timeMax = Math.max(timeMax, r.avgTimeMs);
                }
            }
            this.maxSize = sizeMax;
            this.maxTimeMs = timeMax;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int leftMargin = 70, rightMargin = 230, topMargin = 30, bottomMargin = 50;
            int width = getWidth(), height = getHeight();
            int plotLeft = leftMargin, plotRight = width - rightMargin;
            int plotTop = topMargin, plotBottom = height - bottomMargin;
            int plotWidth = Math.max(10, plotRight - plotLeft);
            int plotHeight = Math.max(10, plotBottom - plotTop);

            // gridlines + axis labels
            g2.setColor(new Color(0xE0E0E0));
            for (int i = 0; i <= 5; i++) {
                int y = plotTop + i * plotHeight / 5;
                g2.drawLine(plotLeft, y, plotRight, y);
            }
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(plotLeft, plotBottom, plotRight, plotBottom);
            g2.drawLine(plotLeft, plotTop, plotLeft, plotBottom);
            g2.drawString("Input size (n)", plotLeft + plotWidth / 2 - 40, height - 12);
            g2.rotate(-Math.PI / 2);
            g2.drawString("Time (ms)", -(plotTop + plotHeight / 2) - 30, 18);
            g2.rotate(Math.PI / 2);
            for (int i = 0; i <= 5; i++) {
                double timeVal = maxTimeMs * (5 - i) / 5.0;
                int y = plotTop + i * plotHeight / 5;
                g2.drawString(String.format("%.1f", timeVal), 8, y + 4);
            }

            // one polyline per series, plus a legend entry on the right
            int seriesIndex = 0;
            int legendY = topMargin;
            for (Map.Entry<String, List<ComplexityRecord>> entry : series.entrySet()) {
                Color color = palette[seriesIndex % palette.length];
                List<ComplexityRecord> points = entry.getValue();

                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.2f));
                int prevX = -1, prevY = -1;
                for (ComplexityRecord r : points) {
                    int x = plotLeft + (int) (plotWidth * (r.size / (double) maxSize));
                    int y = plotBottom - (int) (plotHeight * (r.avgTimeMs / maxTimeMs));
                    if (prevX >= 0) {
                        g2.drawLine(prevX, prevY, x, y);
                    }
                    g2.fill(new Ellipse2D.Float(x - 3, y - 3, 6, 6));
                    prevX = x;
                    prevY = y;
                }

                g2.fillRect(plotRight + 15, legendY, 12, 12);
                g2.setColor(Color.BLACK);
                g2.drawString(entry.getKey(), plotRight + 32, legendY + 11);
                legendY += 18;

                seriesIndex++;
            }
        }
    }
}
