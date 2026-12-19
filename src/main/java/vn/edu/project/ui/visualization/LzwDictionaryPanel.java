package vn.edu.project.ui.visualization;

import vn.edu.project.visualization.lzw.LzwTrace;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public final class LzwDictionaryPanel extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public LzwDictionaryPanel() {
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new Object[]{"Code", "Prefix", "Suffix", "Entry"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(23);
        table.setFont(new Font("Monospaced", Font.PLAIN, 12));
        table.getTableHeader().setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class,
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean selected,
                            boolean focused,
                            int row,
                            int column) {

                        Component component =
                                super.getTableCellRendererComponent(
                                        table, value, selected, focused,
                                        row, column
                                );

                        if (!selected) {
                            component.setBackground(
                                    row % 2 == 0
                                            ? Color.WHITE
                                            : new Color(245, 247, 250)
                            );
                        }

                        return component;
                    }
                });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void showEntries(
            List<LzwTrace.DictionaryEntry> entries,
            int dictionarySize,
            Integer highlightedCode) {

        model.setRowCount(0);

        int count = Math.min(dictionarySize, entries.size());

        for (int i = 0; i < count; i++) {
            LzwTrace.DictionaryEntry entry = entries.get(i);

            model.addRow(new Object[]{
                    entry.code(),
                    entry.prefixCode(),
                    String.format("0x%02X", entry.suffixByte()),
                    describeEntry(entry)
            });
        }

        if (highlightedCode != null) {
            for (int row = 0; row < model.getRowCount(); row++) {
                if (Integer.valueOf(highlightedCode)
                        .equals(model.getValueAt(row, 0))) {
                    table.setRowSelectionInterval(row, row);
                    table.scrollRectToVisible(
                            table.getCellRect(row, 0, true)
                    );
                    break;
                }
            }
        } else {
            table.clearSelection();
        }
    }

    public void clearEntries() {
        model.setRowCount(0);
    }

    private String describeEntry(LzwTrace.DictionaryEntry entry) {
        return "[" + entry.prefixCode()
                + ", " + byteText(entry.suffixByte()) + "]";
    }

    private String byteText(int value) {
        if (value >= 32 && value <= 126) {
            return "'" + (char) value + "'";
        }
        return String.format("0x%02X", value);
    }
}
