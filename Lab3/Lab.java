import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class Lab extends JFrame {
    private DrawingPanel drawingPanel;
    private JComboBox<String> algorithmComboBox;
    private JButton drawButton;
    private JButton clearButton;
    private JTextArea logTextArea;
    private JTextField x1Field, y1Field, x2Field, y2Field, radiusField;

    private List<Point> lastDrawnPoints = new ArrayList<>();
    private long lastExecutionTime = 0;

    public Lab() {
        setTitle("Базовые растровые алгоритмы - Лабораторная работа 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeComponents();
        setupLayout();

        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    private void initializeComponents() {
        drawingPanel = new DrawingPanel();
        drawingPanel.setBackground(Color.WHITE);

        String[] algorithms = {
                "Пошаговый алгоритм (отрезок)",
                "Алгоритм ЦДА (отрезок)",
                "Алгоритм Брезенхема (отрезок)",
                "Алгоритм Брезенхема (окружность)"
        };
        algorithmComboBox = new JComboBox<>(algorithms);

        drawButton = new JButton("Нарисовать");
        clearButton = new JButton("Очистить");

        logTextArea = new JTextArea(10, 30);
        logTextArea.setEditable(false);
        logTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        x1Field = new JTextField("100", 5);
        y1Field = new JTextField("100", 5);
        x2Field = new JTextField("200", 5);
        y2Field = new JTextField("150", 5);
        radiusField = new JTextField("50", 5);

        setupEventListeners();
    }

    private void setupLayout() {
        JPanel controlPanel = new JPanel(new FlowLayout());

        controlPanel.add(new JLabel("Алгоритм:"));
        controlPanel.add(algorithmComboBox);

        controlPanel.add(new JLabel("x1:"));
        controlPanel.add(x1Field);
        controlPanel.add(new JLabel("y1:"));
        controlPanel.add(y1Field);
        controlPanel.add(new JLabel("x2:"));
        controlPanel.add(x2Field);
        controlPanel.add(new JLabel("y2:"));
        controlPanel.add(y2Field);
        controlPanel.add(new JLabel("Радиус:"));
        controlPanel.add(radiusField);

        controlPanel.add(drawButton);
        controlPanel.add(clearButton);

        add(controlPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(new JScrollPane(drawingPanel));
        splitPane.setRightComponent(new JScrollPane(logTextArea));
        splitPane.setDividerLocation(600);

        add(splitPane, BorderLayout.CENTER);
    }

    private void setupEventListeners() {
        drawButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                drawSelectedAlgorithm();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                drawingPanel.clear();
                logTextArea.setText("");
                lastDrawnPoints.clear();
            }
        });
    }

    private void drawSelectedAlgorithm() {
        try {
            int x1 = Integer.parseInt(x1Field.getText());
            int y1 = Integer.parseInt(y1Field.getText());
            int x2 = Integer.parseInt(x2Field.getText());
            int y2 = Integer.parseInt(y2Field.getText());
            int radius = Integer.parseInt(radiusField.getText());

            String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
            lastDrawnPoints.clear();
            logTextArea.setText("");

            long startTime = System.nanoTime();

            switch (selectedAlgorithm) {
                case "Пошаговый алгоритм (отрезок)":
                    stepByStepLine(x1, y1, x2, y2);
                    break;
                case "Алгоритм ЦДА (отрезок)":
                    ddaLine(x1, y1, x2, y2);
                    break;
                case "Алгоритм Брезенхема (отрезок)":
                    bresenhamLine(x1, y1, x2, y2);
                    break;
                case "Алгоритм Брезенхема (окружность)":
                    bresenhamCircle(x1, y1, radius);
                    break;
            }

            long endTime = System.nanoTime();
            lastExecutionTime = endTime - startTime;

            logTextArea.append("=== ВРЕМЯ ВЫПОЛНЕНИЯ ===\n");
            logTextArea.append(String.format("Алгоритм: %s\n", selectedAlgorithm));
            logTextArea.append(String.format("Время: %.3f миллисекунд\n", lastExecutionTime / 1_000_000.0));
            logTextArea.append("\n");

            drawingPanel.setPoints(lastDrawnPoints);
            drawingPanel.repaint();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Пожалуйста, введите корректные числовые значения", "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void stepByStepLine(int x1, int y1, int x2, int y2) {
        logTextArea.append("=== ПОШАГОВЫЙ АЛГОРИТМ ===\n");
        logTextArea.append(String.format("Отрезок от (%d, %d) до (%d, %d)\n", x1, y1, x2, y2));

        if (x1 == x2 && y1 == y2) {
            lastDrawnPoints.add(new Point(x1, y1));
            return;
        }

        float dx = (float) x2 - x1;
        float dy = (float) y2 - y1;
        float steps = Math.max(Math.abs(dx), Math.abs(dy));

        float xInc = dx / steps;
        float yInc = dy / steps;

        float x = x1;
        float y = y1;

        logTextArea.append("Вычисления:\n");
        logTextArea.append("dx = " + dx + ", dy = " + dy + ", steps = " + steps + "\n");
        logTextArea
                .append("xInc = " + String.format("%.3f", xInc) + ", yInc = " + String.format("%.3f", yInc) + "\n\n");
        logTextArea.append("Шаг | x      | y      | Округлено\n");
        logTextArea.append("----|--------|--------|----------\n");

        for (int i = 0; i <= steps; i++) {
            int px = Math.round(x);
            int py = Math.round(y);

            lastDrawnPoints.add(new Point(px, py));
            logTextArea.append(String.format("%3d | %6.2f | %6.2f | (%3d, %3d)\n",
                    i, x, y, px, py));

            x += xInc;
            y += yInc;
        }
    }

    private void ddaLine(int x1, int y1, int x2, int y2) {
        logTextArea.append("=== АЛГОРИТМ ЦДА ===\n");
        logTextArea.append(String.format("Отрезок от (%d, %d) до (%d, %d)\n", x1, y1, x2, y2));

        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        float x = x1;
        float y = y1;

        logTextArea.append("Вычисления:\n");
        logTextArea.append("dx = " + dx + ", dy = " + dy + ", steps = " + steps + "\n");
        logTextArea.append("x = " + x + ", y = " + y + "\n\n");
        logTextArea.append("Шаг | x      | y      | Округлено\n");
        logTextArea.append("----|--------|--------|----------\n");

        for (int i = 0; i <= steps; i++) {
            int px = Math.round(x);
            int py = Math.round(y);

            lastDrawnPoints.add(new Point(px, py));
            logTextArea.append(String.format("%3d | %6.2f | %6.2f | (%3d, %3d)\n",
                    i, x, y, px, py));

            x += (float) dx / steps;
            y += (float) dy / steps;
        }
    }

    private void bresenhamLine(int x1, int y1, int x2, int y2) {
        logTextArea.append("=== АЛГОРИТМ БРЕЗЕНХЕМА (ОТРЕЗОК) ===\n");

        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        boolean steep = dy > dx;

        if (steep) {
            int temp = x1;
            x1 = y1;
            y1 = temp;
            temp = x2;
            x2 = y2;
            y2 = temp;
            temp = dx;
            dx = dy;
            dy = temp;
        }

        if (x1 > x2) {
            int temp = x1;
            x1 = x2;
            x2 = temp;
            temp = y1;
            y1 = y2;
            y2 = temp;
        }

        int yStep = (y1 < y2) ? 1 : -1;

        int error = 2 * dy - dx;
        int x = x1;
        int y = y1;

        logTextArea.append(String.format("Отрезок от (%d, %d) до (%d, %d)\n", x1, y1, x2, y2));
        logTextArea.append("Вычисления:\n");
        logTextArea.append("dx = " + dx + ", dy = " + dy + "\n");
        logTextArea.append("Начальная ошибка E' = 2*dy - dx = " + error + "\n\n");
        logTextArea.append("Шаг | x  | y  | Ошибка | Действие\n");
        logTextArea.append("----|----|----|--------|----------\n");

        int step = 0;
        while (x <= x2) {
            if (steep) {
                lastDrawnPoints.add(new Point(y, x));
            } else {
                lastDrawnPoints.add(new Point(x, y));
            }

            String action;
            if (error > 0) {
                y += yStep;
                error += 2 * (dy - dx);
                action = "(x+1, y" + (yStep > 0 ? "+1" : "-1") + ")";
            } else {
                error += 2 * dy;
                action = "(x+1, y)";
            }

            logTextArea.append(String.format("%3d | %2d | %2d | %6d | %s\n",
                    step, x, y, error, action));

            x++;
            step++;

            if (step > 1600)
                break;
        }
    }

    private void bresenhamCircle(int cx, int cy, int radius) {
        logTextArea.append("=== АЛГОРИТМ БРЕЗЕНХЕМА (ОКРУЖНОСТЬ) ===\n");
        logTextArea.append(String.format("Центр: (%d, %d), Радиус: %d\n", cx, cy, radius));

        int x = 0;
        int y = radius;
        int error = 3 - 2 * radius;

        logTextArea.append("Вычисления:\n");
        logTextArea.append("Начальные: x = 0, y = " + radius + "\n");
        logTextArea.append("Начальная ошибка E = 3 - 2*R = " + error + "\n\n");
        logTextArea.append("Шаг | x | y | Ошибка | Действие\n");
        logTextArea.append("----|---|---|--------|----------\n");

        int step = 0;
        while (x <= y) {
            drawCirclePoints8(cx, cy, x, y);

            String action;
            if (error >= 0) {
                error += 4 * (x - y) + 10;
                y--;
                action = "E >= 0: x+1, y-1";
            } else {
                error += 4 * x + 6;
                action = "E < 0: x+1";
            }

            logTextArea.append(String.format("%3d | %1d | %1d | %6d | %s\n",
                    step, x, y, error, action));

            x++;
            step++;
        }
    }

    private void drawCirclePoints8(int cx, int cy, int x, int y) {
        lastDrawnPoints.add(new Point(cx + x, cy + y));
        lastDrawnPoints.add(new Point(cx + x, cy - y));
        lastDrawnPoints.add(new Point(cx - x, cy + y));
        lastDrawnPoints.add(new Point(cx - x, cy - y));

        lastDrawnPoints.add(new Point(cx + y, cy + x));
        lastDrawnPoints.add(new Point(cx + y, cy - x));
        lastDrawnPoints.add(new Point(cx - y, cy + x));
        lastDrawnPoints.add(new Point(cx - y, cy - x));
    }

    class DrawingPanel extends JPanel {
        private List<Point> points = new ArrayList<>();
        private final int GRID_SIZE = 15;

        public void setPoints(List<Point> points) {
            this.points = new ArrayList<>(points);
        }

        public void clear() {
            points.clear();
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            drawGrid(g2d);
            drawAxes(g2d);
            drawPoints(g2d);
        }

        private void drawGrid(Graphics2D g2d) {
            g2d.setColor(Color.GRAY);

            int width = getWidth();
            int height = getHeight();

            for (int x = 0; x < width; x += GRID_SIZE) {
                g2d.drawLine(x, 0, x, height);
            }

            for (int y = 0; y < height; y += GRID_SIZE) {
                g2d.drawLine(0, y, width, y);
            }
        }

        private void drawAxes(Graphics2D g2d) {
            g2d.setColor(Color.BLACK);
            int centerX = 5;
            int centerY = 5;

            g2d.drawLine(0, centerY, getWidth(), centerY);
            g2d.drawLine(centerX, 0, centerX, getHeight());

            g2d.drawString("X", getWidth() - 10, centerY + 10);
            g2d.drawString("Y", centerX + 5, getHeight() - 5);
        }

        private void drawPoints(Graphics2D g2d) {
            g2d.setColor(Color.RED);

            for (Point p : points) {
                g2d.fillRect(p.x, p.y, 1, 1);
            }
        }
    }

    public static void main(String[] args) {
        new Lab().setVisible(true);
    }
}