package app.race;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class RaceTrackPanel extends JPanel {

    private static final Color[] CAR_COLORS = {
            new Color(0xE63946), new Color(0x2A9D8F), new Color(0xF4A261),
            new Color(0x264653), new Color(0x9B5DE5), new Color(0x00B4D8),
            new Color(0xFFB703)
    };
    private static final int LANE_HEIGHT = 60;
    private static final int ROW_GAP = 6;
    private static final int NAME_COLUMN_WIDTH = 200;
    private static final int STATUS_COLUMN_WIDTH = 190;
    private static final int FINISH_FLAG_WIDTH = 20;
    private static final int SIDE_PADDING = 16;
    private static final int CAR_WIDTH = 46;
    private static final int CAR_HEIGHT = 22;

    private final List<RaceVisualizer.Racer> racers;

    public RaceTrackPanel(List<RaceVisualizer.Racer> racers) {
        this.racers = racers;
        setOpaque(true);
        setBackground(new Color(0xEDEDED));
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int trackLeft = SIDE_PADDING + NAME_COLUMN_WIDTH;
        int trackRight = width - SIDE_PADDING - STATUS_COLUMN_WIDTH - FINISH_FLAG_WIDTH;
        int trackWidth = Math.max(50, trackRight - trackLeft);

        for (int i = 0; i < racers.size(); i++) {
            RaceVisualizer.Racer racer = racers.get(i);
            int rowTop = SIDE_PADDING + i * (LANE_HEIGHT + ROW_GAP);
            int laneCenterY = rowTop + LANE_HEIGHT / 2;
            Color carColor = CAR_COLORS[i % CAR_COLORS.length];

            drawNameColumn(g2, racer, rowTop, laneCenterY, carColor);
            drawLane(g2, rowTop, trackLeft, trackRight);
            drawFinishFlag(g2, trackRight, rowTop);

            int carX = trackLeft + (int) (racer.progress * (trackWidth - CAR_WIDTH));
            drawCar(g2, carX, laneCenterY - CAR_HEIGHT / 2, carColor);

            drawStatusColumn(g2, racer, trackRight + FINISH_FLAG_WIDTH, laneCenterY);
        }
    }

    private void drawNameColumn(Graphics2D g2, RaceVisualizer.Racer racer, int rowTop, int laneCenterY, Color accent) {
        g2.setColor(accent);
        g2.fillRoundRect(SIDE_PADDING, rowTop, 6, LANE_HEIGHT - 8, 3, 3);
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
        g2.drawString(racer.name, SIDE_PADDING + 14, laneCenterY + 5);
    }

    private void drawLane(Graphics2D g2, int rowTop, int trackLeft, int trackRight) {
        g2.setColor(new Color(0x555555));
        g2.fillRoundRect(trackLeft, rowTop, trackRight - trackLeft, LANE_HEIGHT - 8, 8, 8);
        g2.setColor(Color.WHITE);
        float[] dash = {14f, 14f};
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0));
        int midY = rowTop + (LANE_HEIGHT - 8) / 2;
        g2.drawLine(trackLeft + 6, midY, trackRight - 6, midY);
    }

    private void drawFinishFlag(Graphics2D g2, int trackRight, int rowTop) {
        int size = 5;
        int rows = (LANE_HEIGHT - 8) / size;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < FINISH_FLAG_WIDTH / size; col++) {
                boolean black = (row + col) % 2 == 0;
                g2.setColor(black ? Color.BLACK : Color.WHITE);
                g2.fillRect(trackRight + col * size, rowTop + row * size, size, size);
            }
        }
    }

    private void drawStatusColumn(Graphics2D g2, RaceVisualizer.Racer racer, int columnLeft, int laneCenterY) {
        g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
        String text;
        if (racer.finished) {
            g2.setColor(new Color(0x1B7A3D));
            text = String.format("\u2713 %.1f ms", racer.elapsedMs());
        } else {
            g2.setColor(Color.GRAY);
            text = String.format("%.0f%%", racer.progress * 100);
        }
        g2.drawString(text, columnLeft + 12, laneCenterY + 5);
    }

    private void drawCar(Graphics2D g2, int x, int y, Color color) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Float(x, y, CAR_WIDTH, CAR_HEIGHT, 10, 10));
        g2.setColor(new Color(0xCFF4FF));
        g2.fillRoundRect(x + CAR_WIDTH - 18, y + 3, 12, CAR_HEIGHT - 6, 4, 4);
        g2.setColor(Color.BLACK);
        g2.fillOval(x + 5, y + CAR_HEIGHT - 6, 10, 10);
        g2.fillOval(x + CAR_WIDTH - 15, y + CAR_HEIGHT - 6, 10, 10);
        g2.setColor(color.darker());
        g2.draw(new RoundRectangle2D.Float(x, y, CAR_WIDTH, CAR_HEIGHT, 10, 10));
    }

    @Override
    public Dimension getPreferredSize() {
        int height = SIDE_PADDING * 2 + racers.size() * (LANE_HEIGHT + ROW_GAP);
        return new Dimension(SIDE_PADDING * 2 + NAME_COLUMN_WIDTH + 480 + FINISH_FLAG_WIDTH + STATUS_COLUMN_WIDTH, height);
    }
}