import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

public class RLECompressor extends JFrame {
    private JButton loadButton, compressButton, decompressButton;
    private JLabel originalSizeLabel, compressedSizeLabel, ratioLabel;
    private BufferedImage originalImage;
    private byte[] compressedData;
    private int width, height;
    private JFileChooser fileChooser;
    private String originalFileName;

    public RLECompressor() {
        setTitle("RLE Image Compressor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        fileChooser = new JFileChooser("C:\\JAVA.KG\\Lab2\\test");

        loadButton = new JButton("Load Image");
        compressButton = new JButton("Compress");
        decompressButton = new JButton("Decompress");
        originalSizeLabel = new JLabel("Original: -");
        compressedSizeLabel = new JLabel("Compressed: -");
        ratioLabel = new JLabel("Ratio: -");

        add(loadButton);
        add(compressButton);
        add(decompressButton);
        add(originalSizeLabel);
        add(compressedSizeLabel);
        add(ratioLabel);

        loadButton.addActionListener(e -> loadImage());
        compressButton.addActionListener(e -> compressImage());
        decompressButton.addActionListener(e -> decompressImage());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadImage() {
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

            File selectedFile = fileChooser.getSelectedFile();
            try {
                originalImage = ImageIO.read(selectedFile);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + e.getMessage());
            }
            originalFileName = selectedFile.getName();

            width = originalImage.getWidth();
            height = originalImage.getHeight();
            long originalSize = (long) width * height * 3;
            originalSizeLabel.setText("Original: " + originalSize + " bytes");
            compressedSizeLabel.setText("Compressed: -");
            ratioLabel.setText("Ratio: -");

            JOptionPane.showMessageDialog(this, "Image loaded: " + originalFileName);

        }
    }

    private void compressImage() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this, "Please load an image first.");
            return;
        }

        int[] rgbData = originalImage.getRGB(0, 0, width, height, null, 0, width);
        byte[] pixelData = new byte[rgbData.length * 3];

        for (int i = 0; i < rgbData.length; i++) {
            int rgb = rgbData[i];
            pixelData[i * 3] = (byte) ((rgb >> 16) & 0xFF);
            pixelData[i * 3 + 1] = (byte) ((rgb >> 8) & 0xFF);
            pixelData[i * 3 + 2] = (byte) (rgb & 0xFF);
        }

        compressedData = rleCompress(pixelData);

        double ratio = (double) compressedData.length / (pixelData.length) * 100;
        compressedSizeLabel.setText("Compressed: " + compressedData.length + " bytes");
        ratioLabel.setText(String.format("Ratio: %.1f%%", ratio));
    }

    private void decompressImage() {
        if (compressedData == null) {
            JOptionPane.showMessageDialog(this, "No compressed data available.");
            return;
        }

        byte[] decompressedData = rleDecompress(compressedData);
        BufferedImage decompressedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int[] rgbData = new int[width * height];

        for (int i = 0; i < rgbData.length; i++) {
            int r = decompressedData[i * 3] & 0xFF;
            int g = decompressedData[i * 3 + 1] & 0xFF;
            int b = decompressedData[i * 3 + 2] & 0xFF;
            rgbData[i] = (r << 16) | (g << 8) | b;
        }

        decompressedImage.setRGB(0, 0, width, height, rgbData, 0, width);

        String baseName = getBaseName(originalFileName);
        String decompressedFileName = baseName + "_decompressed.png";
        File outputFile = new File(decompressedFileName);

        try {
            ImageIO.write(decompressedImage, "png", outputFile);
            JOptionPane.showMessageDialog(this, "Decompressed image saved as:\n" + decompressedFileName
                    + "\nIn directory:\n" + new File(".").getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving decompressed image: " + ex.getMessage());
        }
    }

    private String getBaseName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    private byte[] rleCompress(byte[] data) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int count = 1;

        for (int i = 1; i <= data.length; i++) {
            if (i < data.length && data[i] == data[i - 1] && count < 255) {
                count++;
            } else {
                output.write(count);
                output.write(data[i - 1]);
                count = 1;
            }
        }
        return output.toByteArray();
    }

    private byte[] rleDecompress(byte[] data) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (int i = 0; i < data.length; i += 2) {
            int count = data[i] & 0xFF;
            byte value = data[i + 1];
            for (int j = 0; j < count; j++) {
                output.write(value);
            }
        }
        return output.toByteArray();
    }

    public static void main(String[] args) {
        new RLECompressor().setSize(700, 100);
        ;
    }
}