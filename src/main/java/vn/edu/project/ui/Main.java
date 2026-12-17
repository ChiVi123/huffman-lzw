package vn.edu.project.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ex) {
                System.err.println(
                        "Không thể thiết lập giao diện hệ thống: "
                                + ex.getMessage()
                );
            }

            new MainFrame().setVisible(true);
        });
    }
}
