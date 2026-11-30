package vn.edu.project.ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Huffman & LZW – Compression Lab");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new JLabel("Project scaffold – thuật toán sẽ được triển khai ở giai đoạn tiếp theo.",
                    SwingConstants.CENTER));
            frame.setSize(760, 420);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
