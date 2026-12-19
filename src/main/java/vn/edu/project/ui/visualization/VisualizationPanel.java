package vn.edu.project.ui.visualization;

import javax.swing.*;
import java.awt.BorderLayout;

public final class VisualizationPanel extends JPanel {

    public VisualizationPanel() {
        setLayout(new BorderLayout());

        JTabbedPane algorithmTabs = new JTabbedPane();
        algorithmTabs.addTab(
                "Huffman",
                new HuffmanVisualizationPanel()
        );

        algorithmTabs.addTab(
                "LZW",
                new LzwVisualizationPanel()
        );

        add(algorithmTabs, BorderLayout.CENTER);
    }
}