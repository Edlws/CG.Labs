import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class Lab extends JFrame {
    private JComboBox<String> modelSelector;
    private JPanel colorPreview;
    private JPanel controlsPanel;
    private JSlider cyanSlider, magentaSlider, yellowSlider, blackSlider;
    private JSlider redSlider, greenSlider, blueSlider;
    private JSlider hueSlider, lightnessSlider, saturationSlider;
    private JTextArea resultsArea;
    private Color currentColor;
    private String currentModel;

    public Lab() {
        setTitle("Цветовые модели - CMYK-RGB-HLS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Выберите цветовую модель:"));
        modelSelector = new JComboBox<>(new String[] { "CMYK", "RGB", "HLS" });
        topPanel.add(modelSelector);
        add(topPanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        colorPreview = new JPanel();
        colorPreview.setPreferredSize(new Dimension(200, 100));
        colorPreview.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        leftPanel.add(colorPreview, BorderLayout.NORTH);

        controlsPanel = new JPanel();
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        leftPanel.add(new JScrollPane(controlsPanel), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Результаты в других моделях"));
        resultsArea = new JTextArea(15, 25);
        resultsArea.setEditable(false);
        rightPanel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel, BorderLayout.CENTER);

        modelSelector.addActionListener(e -> {
            currentModel = (String) modelSelector.getSelectedItem();
            updateControlsPanel();
            updateColorFromCurrentModel();
        });

        setVisible(true);
        updateColorFromCurrentModel();
    }

    private void updateControlsPanel() {
        controlsPanel.removeAll();

        switch (currentModel) {
            case "CMYK":
                createCMYKControls();
                break;
            case "RGB":
                createRGBControls();
                break;
            case "HLS":
                createHLSControls();
                break;
        }

        controlsPanel.revalidate();
        controlsPanel.repaint();
    }

    private void createCMYKControls() {
        cyanSlider = createSliderWithLabel("Cyan (C):", 0, 100, 0);
        magentaSlider = createSliderWithLabel("Magenta (M):", 0, 100, 0);
        yellowSlider = createSliderWithLabel("Yellow (Y):", 0, 100, 0);
        blackSlider = createSliderWithLabel("Black (K):", 0, 100, 0);

        addSyncListeners(cyanSlider, 0, 100);
        addSyncListeners(magentaSlider, 0, 100);
        addSyncListeners(yellowSlider, 0, 100);
        addSyncListeners(blackSlider, 0, 100);
    }

    private void createRGBControls() {
        redSlider = createSliderWithLabel("Red (R):", 0, 255, 0);
        greenSlider = createSliderWithLabel("Green (G):", 0, 255, 0);
        blueSlider = createSliderWithLabel("Blue (B):", 0, 255, 0);

        addSyncListeners(redSlider, 0, 255);
        addSyncListeners(greenSlider, 0, 255);
        addSyncListeners(blueSlider, 0, 255);
    }

    private void createHLSControls() {
        hueSlider = createSliderWithLabel("Hue (H):", 0, 360, 0);
        lightnessSlider = createSliderWithLabel("Lightness (L):", 0, 100, 0);
        saturationSlider = createSliderWithLabel("Saturation (S):", 0, 100, 0);

        addSyncListeners(hueSlider, 0, 360);
        addSyncListeners(lightnessSlider, 0, 100);
        addSyncListeners(saturationSlider, 0, 100);
    }

    private JSlider createSliderWithLabel(String label, int min, int max, int value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(label), BorderLayout.NORTH);

        JSlider slider = new JSlider(min, max, value);
        panel.add(slider, BorderLayout.CENTER);

        controlsPanel.add(panel);
        return slider;
    }

    private void addSyncListeners(JSlider slider, int min, int max) {
        slider.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                updateColorFromCurrentModel();
            }
        });

    }

    private void updateColorFromCurrentModel() {
        if (currentModel == null)
            return;

        switch (currentModel) {
            case "CMYK":
                updateColorFromCMYK();
                break;
            case "RGB":
                updateColorFromRGB();
                break;
            case "HLS":
                updateColorFromHLS();
                break;
        }
        colorPreview.setBackground(currentColor);
        updateResults();
    }

    private void updateColorFromCMYK() {
        float c = cyanSlider.getValue() / 100f;
        float m = magentaSlider.getValue() / 100f;
        float y = yellowSlider.getValue() / 100f;
        float k = blackSlider.getValue() / 100f;

        currentColor = cmykToRgb(c, m, y, k);
    }

    private void updateColorFromRGB() {
        int r = redSlider.getValue();
        int g = greenSlider.getValue();
        int b = blueSlider.getValue();

        currentColor = new Color(r, g, b);
    }

    private void updateColorFromHLS() {
        float h = hueSlider.getValue() / 360f;
        float l = lightnessSlider.getValue() / 100f;
        float s = saturationSlider.getValue() / 100f;

        currentColor = hlsToRgb(h, l, s);
    }

    private Color cmykToRgb(float c, float m, float y, float k) {
        float r = (1 - c) * (1 - k);
        float g = (1 - m) * (1 - k);
        float b = (1 - y) * (1 - k);

        return new Color(r, g, b);
    }

    private Color hlsToRgb(float h, float l, float s) {
        float r, g, b;

        if (s == 0) {
            r = g = b = l;
        } else {
            float q = l < 0.5 ? l * (1 + s) : l + s - l * s;
            float p = 2 * l - q;
            r = hueToRgb(p, q, h + 1f / 3f);
            g = hueToRgb(p, q, h);
            b = hueToRgb(p, q, h - 1f / 3f);
        }

        return new Color(r, g, b);
    }

    private float hueToRgb(float p, float q, float t) {
        if (t < 0)
            t += 1;
        if (t > 1)
            t -= 1;
        if (t < 1f / 6f)
            return p + (q - p) * 6 * t;
        if (t < 1f / 2f)
            return q;
        if (t < 2f / 3f)
            return p + (q - p) * (2f / 3f - t) * 6;
        return p;
    }

    private void updateResults() {
        StringBuilder sb = new StringBuilder();

        float[] cmyk = rgbToCmyk(currentColor);
        int[] rgb = { currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue() };
        float[] hls = rgbToHls(currentColor);

        sb.append("CMYK\n");
        sb.append(String.format("Cyan: %.1f%%\n", cmyk[0] * 100));
        sb.append(String.format("Magenta: %.1f%%\n", cmyk[1] * 100));
        sb.append(String.format("Yellow: %.1f%%\n", cmyk[2] * 100));
        sb.append(String.format("Black: %.1f%%\n\n", cmyk[3] * 100));

        sb.append("RGB\n");
        sb.append(String.format("Red: %d\n", rgb[0]));
        sb.append(String.format("Green: %d\n", rgb[1]));
        sb.append(String.format("Blue: %d\n\n", rgb[2]));

        sb.append("HLS\n");
        sb.append(String.format("Hue: %.1f°\n", hls[0] * 360));
        sb.append(String.format("Lightness: %.1f%%\n", hls[1] * 100));
        sb.append(String.format("Saturation: %.1f%%\n", hls[2] * 100));

        resultsArea.setText(sb.toString());
    }

    private float[] rgbToCmyk(Color color) {
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;

        float k = 1 - Math.max(r, Math.max(g, b));
        float c = (1 - r - k) / (1 - k);
        float m = (1 - g - k) / (1 - k);
        float y = (1 - b - k) / (1 - k);

        if (Float.isNaN(c))
            c = 0;
        if (Float.isNaN(m))
            m = 0;
        if (Float.isNaN(y))
            y = 0;

        return new float[] { c, m, y, k };
    }

    private float[] rgbToHls(Color color) {
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;

        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float h, s, l = (max + min) / 2;

        if (max == min) {
            h = s = 0;
        } else {
            float d = max - min;

            if (l > 0.5) {
                s = d / (2 - max - min);
            } else {
                s = d / (max + min);
            }
            if (max == r) {
                h = (g - b) / d + (g < b ? 6 : 0);
            } else if (max == g) {
                h = (b - r) / d + 2;
            } else {
                h = (r - g) / d + 4;
            }
            h /= 6;
        }

        return new float[] { h, l, s };
    }

    public static void main(String[] args) {
        new Lab().setSize(500, 500);
    }
}