package vn.edu.project.ui.visualization;

import vn.edu.project.visualization.huffman.HuffmanTrace;

import javax.swing.*;
import java.awt.*;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class HuffmanTreePanel extends JPanel {

    private static final int NODE_WIDTH = 76;
    private static final int NODE_HEIGHT = 38;
    private static final int LEAF_GAP = 24;
    private static final int LEVEL_GAP = 75;
    private static final int TREE_GAP = 55;
    private static final int MARGIN = 35;

    private List<HuffmanTrace.Node> forest = List.of();
    private HuffmanTrace.Node selectedLeft;
    private HuffmanTrace.Node selectedRight;
    private HuffmanTrace.Node merged;

    private final Map<HuffmanTrace.Node, Point> positions =
            new IdentityHashMap<>();

    public HuffmanTreePanel() {
        setBackground(new Color(245, 247, 250));
        setPreferredSize(new Dimension(650, 400));
    }

    public void showStep(HuffmanTrace.Step step) {
        forest = step.queueSnapshot();
        selectedLeft = step.left();
        selectedRight = step.right();
        merged = step.merged();

        positions.clear();
        revalidate();
        repaint();
    }

    public void clearTree() {
        forest = List.of();
        selectedLeft = null;
        selectedRight = null;
        merged = null;
        positions.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        if (forest.isEmpty()) {
            g.setColor(Color.GRAY);
            drawCentered(g, "Chưa có dữ liệu Huffman",
                    getWidth() / 2, getHeight() / 2);
            g.dispose();
            return;
        }

        int x = MARGIN;
        int maxDepth = 0;

        for (HuffmanTrace.Node root : forest) {
            int leaves = countLeaves(root);
            int width = Math.max(NODE_WIDTH + 20,
                    leaves * (NODE_WIDTH + LEAF_GAP));

            assignPositions(root, x, 0, width);
            x += width + TREE_GAP;
            maxDepth = Math.max(maxDepth, depth(root));
        }

        setPreferredSize(new Dimension(
                Math.max(getWidth(), x + MARGIN),
                Math.max(350, (maxDepth + 1) * LEVEL_GAP + 100)
        ));

        for (HuffmanTrace.Node root : forest) {
            drawEdges(g, root);
        }

        for (HuffmanTrace.Node root : forest) {
            drawNodes(g, root);
        }

        g.dispose();
    }

    private void assignPositions(
            HuffmanTrace.Node node, int x, int depth, int width) {

        if (node.isLeaf()) {
            positions.put(node, new Point(
                    x + width / 2, MARGIN + depth * LEVEL_GAP
            ));
            return;
        }

        int leftLeaves = countLeaves(node.getLeft());
        int totalLeaves = countLeaves(node);

        int leftWidth = (int) ((long) width * leftLeaves / totalLeaves);
        int rightWidth = width - leftWidth;

        assignPositions(node.getLeft(), x, depth + 1, leftWidth);
        assignPositions(node.getRight(), x + leftWidth,
                depth + 1, rightWidth);

        Point left = positions.get(node.getLeft());
        Point right = positions.get(node.getRight());

        positions.put(node, new Point(
                (left.x + right.x) / 2,
                MARGIN + depth * LEVEL_GAP
        ));
    }

    private void drawEdges(Graphics2D g, HuffmanTrace.Node node) {
        if (node.isLeaf()) {
            return;
        }

        Point parent = positions.get(node);
        Point left = positions.get(node.getLeft());
        Point right = positions.get(node.getRight());

        g.setColor(new Color(115, 125, 140));
        g.setStroke(new BasicStroke(1.5f));

        g.drawLine(parent.x, parent.y + NODE_HEIGHT / 2,
                left.x, left.y - NODE_HEIGHT / 2);
        g.drawLine(parent.x, parent.y + NODE_HEIGHT / 2,
                right.x, right.y - NODE_HEIGHT / 2);

        drawEdges(g, node.getLeft());
        drawEdges(g, node.getRight());
    }

    private void drawNodes(Graphics2D g, HuffmanTrace.Node node) {
        Point point = positions.get(node);

        Color fill = new Color(220, 228, 238);
        if (node == selectedLeft) {
            fill = new Color(155, 205, 255);
        } else if (node == selectedRight) {
            fill = new Color(255, 205, 145);
        } else if (node == merged) {
            fill = new Color(160, 225, 175);
        }

        int x = point.x - NODE_WIDTH / 2;
        int y = point.y - NODE_HEIGHT / 2;

        g.setColor(fill);
        g.fillRoundRect(x, y, NODE_WIDTH, NODE_HEIGHT, 12, 12);
        g.setColor(new Color(75, 85, 100));
        g.drawRoundRect(x, y, NODE_WIDTH, NODE_HEIGHT, 12, 12);

        String label = node.isLeaf()
                ? symbolText(node.getSymbol()) + ":" + node.getFrequency()
                : String.valueOf(node.getFrequency());

        drawCentered(g, label, point.x, point.y + 5);

        if (!node.isLeaf()) {
            drawNodes(g, node.getLeft());
            drawNodes(g, node.getRight());
        }
    }

    private int countLeaves(HuffmanTrace.Node node) {
        if (node.isLeaf()) {
            return 1;
        }
        return countLeaves(node.getLeft()) + countLeaves(node.getRight());
    }

    private int depth(HuffmanTrace.Node node) {
        if (node.isLeaf()) {
            return 0;
        }
        return 1 + Math.max(depth(node.getLeft()), depth(node.getRight()));
    }

    private String symbolText(int symbol) {
        if (symbol == 32) return "SP";
        if (symbol == 10) return "LF";
        if (symbol == 13) return "CR";
        if (symbol == 9) return "TAB";
        if (symbol >= 33 && symbol <= 126) {
            return Character.toString((char) symbol);
        }
        return String.format("%02X", symbol);
    }

    private void drawCentered(Graphics2D g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x - fm.stringWidth(text) / 2, y);
    }
}
