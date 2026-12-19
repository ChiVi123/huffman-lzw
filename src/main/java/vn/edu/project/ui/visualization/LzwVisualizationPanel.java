package vn.edu.project.ui.visualization;

import vn.edu.project.visualization.lzw.LzwTrace;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class LzwVisualizationPanel extends JPanel {

    private final JTextArea inputArea = new JTextArea(3, 40);
    private final JButton fileButton = new JButton("Chọn tệp...");
    private final JButton generateButton = new JButton("Tạo mô phỏng");

    private final JButton resetButton = new JButton("Reset");
    private final JButton previousButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");
    private final JButton playButton = new JButton("Auto Play");

    private final JLabel stepLabel = new JLabel("Bước: -");
    private final JLabel statusLabel =
            new JLabel("Nhập dữ liệu để bắt đầu.");

    private final JLabel positionValue = new JLabel("-");
    private final JLabel actionValue = new JLabel("-");
    private final JLabel prefixValue = new JLabel("-");
    private final JLabel nextByteValue = new JLabel("-");
    private final JLabel emittedValue = new JLabel("-");
    private final JLabel addedValue = new JLabel("-");
    private final JLabel dictionarySizeValue = new JLabel("-");

    private final JTextArea outputArea = new JTextArea(4, 25);
    private final JLabel payloadLabel = new JLabel("Payload: -");

    private final LzwDictionaryPanel dictionaryPanel =
            new LzwDictionaryPanel();

    private final Timer timer;

    private LzwTrace trace;
    private byte[] inputBytes;
    private int currentStep;

    public LzwVisualizationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        timer = new Timer(900, e -> nextStep());

        add(createInputPanel(), BorderLayout.NORTH);
        add(createVisualizationArea(), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);

        fileButton.addActionListener(e -> chooseFile());
        generateButton.addActionListener(e -> generateTrace());

        resetButton.addActionListener(e -> reset());
        previousButton.addActionListener(e -> previousStep());
        nextButton.addActionListener(e -> nextStep());
        playButton.addActionListener(e -> togglePlayback());

        inputArea.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        inputBytes = null;
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        inputBytes = null;
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        inputBytes = null;
                    }
                }
        );

        updateControls();
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Dữ liệu đầu vào"
        ));

        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        panel.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(fileButton);
        buttons.add(generateButton);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createVisualizationArea() {
        JPanel area = new JPanel(new BorderLayout(10, 10));

        JPanel processPanel = new JPanel(new GridLayout(7, 2, 8, 8));
        processPanel.setBorder(BorderFactory.createTitledBorder(
                "Quá trình mã hóa LZW"
        ));

        addInfoRow(processPanel, "Vị trí byte:", positionValue);
        addInfoRow(processPanel, "Hành động:", actionValue);
        addInfoRow(processPanel, "Prefix code:", prefixValue);
        addInfoRow(processPanel, "Byte tiếp theo:", nextByteValue);
        addInfoRow(processPanel, "Mã được xuất:", emittedValue);
        addInfoRow(processPanel, "Mã mới thêm:", addedValue);
        addInfoRow(processPanel, "Kích thước từ điển:", dictionarySizeValue);

        JPanel dictionaryContainer = new JPanel(new BorderLayout());
        dictionaryContainer.setBorder(BorderFactory.createTitledBorder(
                "Từ điển LZW (các mã động)"
        ));
        dictionaryContainer.add(dictionaryPanel, BorderLayout.CENTER);

        JPanel outputPanel = new JPanel(new BorderLayout(5, 5));
        outputPanel.setBorder(BorderFactory.createTitledBorder(
                "Chuỗi mã đầu ra"
        ));

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        outputPanel.add(payloadLabel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        rightPanel.setPreferredSize(new Dimension(360, 400));
        rightPanel.add(dictionaryContainer);
        rightPanel.add(outputPanel);

        area.add(processPanel, BorderLayout.NORTH);
        area.add(rightPanel, BorderLayout.CENTER);

        return area;
    }

    private void addInfoRow(
            JPanel panel, String labelText, JLabel valueLabel) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));

        valueLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));

        panel.add(label);
        panel.add(valueLabel);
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
            byte[] selectedBytes = Files.readAllBytes(path);
            inputArea.setText(
                    "[Đã chọn tệp] " + path.toAbsolutePath()
            );
            inputBytes = selectedBytes;
            generateTrace();
        } catch (IOException ex) {
            showError("Không thể đọc tệp: " + ex.getMessage());
        }
    }

    private void generateTrace() {
        timer.stop();
        playButton.setText("Auto Play");

        if (inputBytes == null) {
            inputBytes = inputArea.getText()
                    .getBytes(StandardCharsets.UTF_8);
        }

        trace = LzwTrace.create(inputBytes);
        currentStep = 0;

        showCurrentStep();
        statusLabel.setText(
                "Đã tạo mô phỏng. Dữ liệu: "
                        + inputBytes.length + " byte."
        );
    }

    private void showCurrentStep() {
        if (trace == null || trace.getSteps().isEmpty()) {
            clearDisplay();
            updateControls();
            return;
        }

        LzwTrace.Step step = trace.getSteps().get(currentStep);

        positionValue.setText(formatPosition(step));
        actionValue.setText(actionText(step.action()));
        prefixValue.setText(formatCode(step.prefixCode()));
        nextByteValue.setText(formatByte(step.nextByte()));
        emittedValue.setText(formatCode(step.emittedCode()));
        addedValue.setText(formatCode(step.addedCode()));
        dictionarySizeValue.setText(
                step.dictionarySize() + " mục"
        );

        dictionaryPanel.showEntries(
                trace.getDictionaryEntries(),
                step.dictionarySize(),
                step.addedCode()
        );

        updateOutput();
        stepLabel.setText(String.format(
                "Bước: %d / %d",
                currentStep + 1,
                trace.getSteps().size()
        ));

        statusLabel.setText(actionDescription(step));
        updateControls();
    }

    private void updateOutput() {
        List<Integer> output = new ArrayList<>();

        for (int i = 0; i <= currentStep; i++) {
            Integer code = trace.getSteps().get(i).emittedCode();
            if (code != null) {
                output.add(code);
            }
        }

        StringBuilder text = new StringBuilder();

        for (int i = 0; i < output.size(); i++) {
            if (i > 0) {
                text.append(" -> ");
            }
            text.append(output.get(i));
        }

        outputArea.setText(text.toString());

        long bits = (long) output.size() * 12;
        payloadLabel.setText(
                "Payload hiện tại: " + bits + " bit (12 bit/mã)"
        );
    }

    private void previousStep() {
        timer.stop();
        playButton.setText("Auto Play");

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
            clearDisplay();
        }

        updateControls();
    }

    private void togglePlayback() {
        if (trace == null
                || currentStep >= trace.getSteps().size() - 1) {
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
        previousButton.setEnabled(
                hasTrace && currentStep > 0 && !playing
        );
        nextButton.setEnabled(
                hasTrace && currentStep < last && !playing
        );
        playButton.setEnabled(
                hasTrace && currentStep < last
        );
    }

    private void clearDisplay() {
        positionValue.setText("-");
        actionValue.setText("-");
        prefixValue.setText("-");
        nextByteValue.setText("-");
        emittedValue.setText("-");
        addedValue.setText("-");
        dictionarySizeValue.setText("-");
        stepLabel.setText("Bước: -");
        outputArea.setText("");
        payloadLabel.setText("Payload: -");
        dictionaryPanel.clearEntries();
    }

    private String formatPosition(LzwTrace.Step step) {
        if (step.action() == LzwTrace.Action.EMIT_EOI) {
            return "Kết thúc";
        }

        if (step.action() == LzwTrace.Action.EMIT_FINAL_PREFIX) {
            return "Cuối dữ liệu";
        }

        return step.inputIndex() + " (byte thứ "
                + (step.inputIndex() + 1) + ")";
    }

    private String formatCode(Integer code) {
        return code == null ? "-" : String.valueOf(code);
    }

    private String formatByte(int value) {
        if (value < 0) return "-";

        if (value >= 32 && value <= 126) {
            return String.format(
                    "%d ('%c')", value, (char) value
            );
        }

        return String.format("%d (0x%02X)", value, value);
    }

    private String actionText(LzwTrace.Action action) {
        return switch (action) {
            case EXTEND_PREFIX -> "EXTEND_PREFIX";
            case EMIT_AND_ADD -> "EMIT_AND_ADD";
            case EMIT_DICTIONARY_FULL -> "EMIT_DICTIONARY_FULL";
            case EMIT_FINAL_PREFIX -> "EMIT_FINAL_PREFIX";
            case EMIT_EOI -> "EMIT_EOI";
        };
    }

    private String actionDescription(LzwTrace.Step step) {
        return switch (step.action()) {
            case EXTEND_PREFIX ->
                    "Tìm thấy chuỗi mở rộng trong từ điển.";
            case EMIT_AND_ADD ->
                    "Xuất mã tiền tố và thêm mục mới vào từ điển.";
            case EMIT_DICTIONARY_FULL ->
                    "Từ điển đầy, xuất mã và không thêm mục mới.";
            case EMIT_FINAL_PREFIX ->
                    "Xuất mã tiền tố cuối cùng.";
            case EMIT_EOI ->
                    "Xuất mã kết thúc EOI (256).";
        };
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Lỗi LZW",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
