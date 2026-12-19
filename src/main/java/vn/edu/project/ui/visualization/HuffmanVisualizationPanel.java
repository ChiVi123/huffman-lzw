package vn.edu.project.ui.visualization;

import vn.edu.project.visualization.huffman.HuffmanTrace;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class HuffmanVisualizationPanel extends JPanel {

    private final JTextArea inputArea = new JTextArea(3, 40);
    private final JButton fileButton = new JButton("Chọn tệp...");
    private final JButton generateButton = new JButton("Tạo mô phỏng");

    private final JButton resetButton = new JButton("Reset");
    private final JButton previousButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");
    private final JButton playButton = new JButton("Auto Play");

    private final JLabel statusLabel = new JLabel("Nhập dữ liệu để bắt đầu.");
    private final JLabel stepLabel = new JLabel("Bước: -");

    private final DefaultListModel<String> frequencyModel =
            new DefaultListModel<>();
    private final JList<String> frequencyList = new JList<>(frequencyModel);

    private final DefaultListModel<String> codeModel =
            new DefaultListModel<>();
    private final JList<String> codeList = new JList<>(codeModel);

    private final HuffmanTreePanel treePanel = new HuffmanTreePanel();
    private final Timer timer;

    private HuffmanTrace trace;
    private int currentStep;
    private byte[] inputBytes;

    public HuffmanVisualizationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        timer = new Timer(900, e -> nextStep());

        add(createInputPanel(), BorderLayout.NORTH);
        add(createVisualizationArea(), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);

        inputArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                inputBytes = null;
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                inputBytes = null;
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                inputBytes = null;
            }
        });

        fileButton.addActionListener(e -> chooseFile());
        generateButton.addActionListener(e -> generateTrace());
        resetButton.addActionListener(e -> reset());
        previousButton.addActionListener(e -> previousStep());
        nextButton.addActionListener(e -> nextStep());
        playButton.addActionListener(e -> togglePlayback());

        updateControls();
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Dữ liệu đầu vào"));

        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setPreferredSize(new Dimension(400, 75));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(fileButton);
        buttons.add(generateButton);

        panel.add(inputScroll, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createVisualizationArea() {
        JPanel area = new JPanel(new BorderLayout(10, 10));

        JPanel treeContainer = new JPanel(new BorderLayout());
        treeContainer.setBorder(BorderFactory.createTitledBorder(
                "Cây Huffman tại bước hiện tại"
        ));

        treeContainer.add(new JScrollPane(treePanel), BorderLayout.CENTER);

        JPanel side = new JPanel(new GridLayout(2, 1, 8, 8));

        JPanel frequencies = new JPanel(new BorderLayout());
        frequencies.setBorder(BorderFactory.createTitledBorder(
                "Tần suất ký tự"
        ));
        frequencies.add(new JScrollPane(frequencyList));

        JPanel codes = new JPanel(new BorderLayout());
        codes.setBorder(BorderFactory.createTitledBorder("Bảng mã Huffman"));
        codes.add(new JScrollPane(codeList));

        side.add(frequencies);
        side.add(codes);
        side.setPreferredSize(new Dimension(230, 300));

        area.add(treeContainer, BorderLayout.CENTER);
        area.add(side, BorderLayout.EAST);
        return area;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Điều khiển mô phỏng"
        ));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(resetButton);
        buttons.add(previousButton);
        buttons.add(nextButton);
        buttons.add(playButton);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.add(stepLabel);
        info.add(statusLabel);

        panel.add(buttons, BorderLayout.WEST);
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();

        try {
            byte[] fileBytes = Files.readAllBytes(path);

            inputArea.setText("[Đã chọn tệp] " + path.toAbsolutePath());

            // Gán sau setText vì DocumentListener sẽ xóa inputBytes.
            inputBytes = fileBytes;

            generateTrace();
        } catch (IOException ex) {
            showError("Không thể đọc tệp: " + ex.getMessage());
        }
    }

    private void generateTrace() {
        timer.stop();

        if (inputBytes == null) {
            inputBytes = inputArea.getText()
                    .getBytes(StandardCharsets.UTF_8);
        }

        trace = HuffmanTrace.create(inputBytes);
        currentStep = 0;

        updateFrequencyTable();
        updateCodeTable();
        showCurrentStep();

        statusLabel.setText(
                "Đã tạo mô phỏng. Dữ liệu: "
                        + inputBytes.length + " byte."
        );
    }

    private void updateFrequencyTable() {
        frequencyModel.clear();

        if (trace == null) return;

        long[] frequencies = trace.getFrequencies();

        for (int i = 0; i < frequencies.length; i++) {
            if (frequencies[i] > 0) {
                frequencyModel.addElement(
                        String.format("%-8s : %d byte",
                                symbolText(i), frequencies[i])
                );
            }
        }
    }

    private void updateCodeTable() {
        codeModel.clear();

        if (trace == null) return;

        for (Map.Entry<Integer, String> entry
                : trace.getCodes().entrySet()) {
            codeModel.addElement(
                    String.format("%-8s : %s",
                            symbolText(entry.getKey()), entry.getValue())
            );
        }
    }

    private void showCurrentStep() {
        if (trace == null || trace.getSteps().isEmpty()) {
            treePanel.clearTree();
            updateControls();
            return;
        }

        HuffmanTrace.Step step = trace.getSteps().get(currentStep);
        treePanel.showStep(step);

        stepLabel.setText(String.format(
                "Bước: %d / %d",
                currentStep,
                trace.getSteps().size() - 1
        ));

        statusLabel.setText(step.description());
        updateControls();
    }

    private void previousStep() {
        timer.stop();

        if (trace != null && currentStep > 0) {
            currentStep--;
            showCurrentStep();
        }
    }

    private void nextStep() {
        if (trace == null) return;

        if (currentStep < trace.getSteps().size() - 1) {
            currentStep++;
            showCurrentStep();
        } else {
            timer.stop();
            playButton.setText("Auto Play");
            updateControls();
        }
    }

    private void reset() {
        timer.stop();
        playButton.setText("Auto Play");

        if (trace != null) {
            currentStep = 0;
            showCurrentStep();
        } else {
            treePanel.clearTree();
        }
        updateControls();
    }

    private void togglePlayback() {
        if (trace == null || currentStep >= trace.getSteps().size() - 1) {
            return;
        }

        if (timer.isRunning()) {
            timer.stop();
            playButton.setText("Auto Play");
        } else {
            timer.start();
            playButton.setText("Pause");
        }
        updateControls();
    }

    private void updateControls() {
        boolean hasTrace = trace != null;
        boolean playing = timer.isRunning();
        int last = hasTrace ? trace.getSteps().size() - 1 : 0;

        resetButton.setEnabled(hasTrace);
        previousButton.setEnabled(hasTrace && currentStep > 0 && !playing);
        nextButton.setEnabled(hasTrace && currentStep < last && !playing);
        playButton.setEnabled(hasTrace && currentStep < last);
    }

    private String symbolText(int symbol) {
        if (symbol == 32) return "SPACE";
        if (symbol == 10) return "LF";
        if (symbol == 13) return "CR";
        if (symbol == 9) return "TAB";
        if (symbol >= 33 && symbol <= 126) {
            return "'" + (char) symbol + "'";
        }
        return String.format("0x%02X", symbol);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE
        );
    }
}
