package vn.edu.project.ui;

import vn.edu.project.service.CompressionService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

public final class CompressionPanel extends JPanel {

    private final CompressionService service = new CompressionService();

    private final JTextField inputField = new JTextField();
    private final JComboBox<String> algorithmBox =
            new JComboBox<>(new String[]{"HUFFMAN", "LZW"});

    private final JButton browseButton = new JButton("Chọn tệp...");
    private final JButton compressButton = new JButton("Nén dữ liệu");
    private final JButton decompressButton = new JButton("Giải nén");

    private final JLabel statusLabel = new JLabel("Sẵn sàng");
    private final JLabel inputSizeLabel = new JLabel("-");
    private final JLabel outputSizeLabel = new JLabel("-");
    private final JLabel ratioLabel = new JLabel("-");
    private final JLabel timeLabel = new JLabel("-");

    private final JProgressBar progressBar = new JProgressBar();

    public CompressionPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        add(createInputPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createStatusPanel(), BorderLayout.SOUTH);

        browseButton.addActionListener(e -> chooseInputFile());
        compressButton.addActionListener(e -> chooseOutputAndRun(true));
        decompressButton.addActionListener(e -> chooseOutputAndRun(false));
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Tệp đầu vào"));

        inputField.setEditable(false);
        panel.add(inputField, BorderLayout.CENTER);
        panel.add(browseButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel algorithmPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        algorithmPanel.setBorder(
                BorderFactory.createTitledBorder("Thuật toán nén"));

        algorithmPanel.add(new JLabel("Chọn thuật toán:"));
        algorithmPanel.add(algorithmBox);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        actionPanel.setBorder(
                BorderFactory.createTitledBorder("Thao tác"));

        compressButton.setPreferredSize(new Dimension(150, 38));
        decompressButton.setPreferredSize(new Dimension(150, 38));

        actionPanel.add(compressButton);
        actionPanel.add(decompressButton);

        JPanel statisticsPanel = new JPanel(new GridLayout(4, 2, 12, 12));
        statisticsPanel.setBorder(
                BorderFactory.createTitledBorder("Kết quả xử lý"));

        statisticsPanel.add(new JLabel("Dung lượng đầu vào:"));
        statisticsPanel.add(inputSizeLabel);

        statisticsPanel.add(new JLabel("Dung lượng đầu ra:"));
        statisticsPanel.add(outputSizeLabel);

        statisticsPanel.add(new JLabel("Compression ratio:"));
        statisticsPanel.add(ratioLabel);

        statisticsPanel.add(new JLabel("Thời gian xử lý:"));
        statisticsPanel.add(timeLabel);

        panel.add(algorithmPanel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(actionPanel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(statisticsPanel);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        progressBar.setIndeterminate(false);
        progressBar.setVisible(false);

        panel.add(statusLabel, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.SOUTH);

        return panel;
    }

    private void chooseInputFile() {
        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            inputField.setText(chooser.getSelectedFile().getAbsolutePath());
            resetStatistics();
            statusLabel.setText("Đã chọn tệp đầu vào.");
        }
    }

    private void chooseOutputAndRun(boolean compress) {
        String inputText = inputField.getText().trim();

        if (inputText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn tệp đầu vào.",
                    "Thiếu dữ liệu",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Path input = Path.of(inputText);

        if (!Files.isRegularFile(input) || !Files.isReadable(input)) {
            showError("Tệp đầu vào không tồn tại hoặc không thể đọc.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(
                input.getFileName().toString()
                        + (compress ? ".hlc" : ".out")
        ));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path output = chooser.getSelectedFile().toPath();

        if (input.toAbsolutePath().normalize()
                .equals(output.toAbsolutePath().normalize())) {
            showError("Tệp đầu ra không được trùng với tệp đầu vào.");
            return;
        }

        String algorithm = (String) algorithmBox.getSelectedItem();
        runOperation(input, output, compress, algorithm);
    }

    private void runOperation(
            Path input,
            Path output,
            boolean compress,
            String algorithm
    ) {
        setBusy(true);
        resetStatistics();
        statusLabel.setText(compress
                ? "Đang nén dữ liệu..."
                : "Đang giải nén dữ liệu...");

        new SwingWorker<long[], Void>() {

            @Override
            protected long[] doInBackground() throws Exception {
                long inputSize = Files.size(input);
                long start = System.nanoTime();

                if (compress) {
                    service.compress(input, output, algorithm);
                } else {
                    service.decompress(input, output);
                }

                long elapsed = System.nanoTime() - start;
                long outputSize = Files.size(output);

                return new long[]{
                        inputSize,
                        outputSize,
                        elapsed
                };
            }

            @Override
            protected void done() {
                setBusy(false);

                try {
                    long[] result = get();

                    long inputSize = result[0];
                    long outputSize = result[1];
                    double elapsedMs = result[2] / 1_000_000.0;

                    inputSizeLabel.setText(formatBytes(inputSize));
                    outputSizeLabel.setText(formatBytes(outputSize));

                    double ratio = inputSize == 0
                            ? 0
                            : outputSize * 100.0 / inputSize;

                    ratioLabel.setText(String.format("%.2f%%", ratio));
                    timeLabel.setText(String.format("%.3f ms", elapsedMs));

                    statusLabel.setText("Hoàn thành. Tệp đầu ra: " + output);

                    JOptionPane.showMessageDialog(
                            CompressionPanel.this,
                            "Xử lý thành công!\nTệp đầu ra: " + output,
                            "Thành công",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Tác vụ bị gián đoạn.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    showError(cause == null
                            ? ex.getMessage()
                            : cause.getMessage());
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        browseButton.setEnabled(!busy);
        compressButton.setEnabled(!busy);
        decompressButton.setEnabled(!busy);
        algorithmBox.setEnabled(!busy);

        progressBar.setVisible(busy);
        progressBar.setIndeterminate(busy);
    }

    private void resetStatistics() {
        inputSizeLabel.setText("-");
        outputSizeLabel.setText("-");
        ratioLabel.setText("-");
        timeLabel.setText("-");
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        }
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private void showError(String message) {
        statusLabel.setText("Có lỗi xảy ra.");
        JOptionPane.showMessageDialog(
                this,
                message == null ? "Lỗi không xác định." : message,
                "Lỗi xử lý",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
