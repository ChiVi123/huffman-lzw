package vn.edu.project.ui;

import javax.swing.*;
import vn.edu.project.ui.visualization.VisualizationPanel;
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
        tabs.addTab(
                "Trực quan thuật toán",
                new VisualizationPanel()
        );

        return tabs;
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
