package vn.edu.project.ui;

import javax.swing.*;
import java.awt.*;

public final class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Huffman & LZW - Compression Lab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainTabs(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        panel.setBackground(new Color(35, 47, 62));

        JLabel title = new JLabel("HUFFMAN & LZW COMPRESSION LAB");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JLabel subtitle = new JLabel(
                "Nghiên cứu và thực nghiệm thuật toán nén dữ liệu");
        subtitle.setForeground(new Color(210, 220, 230));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }

    private JTabbedPane createMainTabs() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Nén / Giải nén", new CompressionPanel());
        tabs.addTab("Trực quan thuật toán", createVisualizationPlaceholder());

        return tabs;
    }

    private JPanel createVisualizationPlaceholder() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel(
                "TRỰC QUAN HÓA THUẬT TOÁN",
                SwingConstants.CENTER
        );
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel description = new JLabel(
                "<html><div style='text-align:center;'>"
                        + "Khu vực phát triển trực quan thuật toán Huffman và LZW."
                        + "<br><br>"
                        + "Huffman: xây dựng và hợp nhất cây mã hóa."
                        + "<br>"
                        + "LZW: theo dõi từ điển và quá trình tạo mã."
                        + "</div></html>",
                SwingConstants.CENTER
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 15));

        panel.add(title, BorderLayout.NORTH);
        panel.add(description, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel status = new JLabel("Compression Lab | Java Swing");
        status.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JLabel version = new JLabel("Huffman & LZW");
        version.setFont(new Font("SansSerif", Font.PLAIN, 11));

        panel.add(status, BorderLayout.WEST);
        panel.add(version, BorderLayout.EAST);

        return panel;
    }
}
