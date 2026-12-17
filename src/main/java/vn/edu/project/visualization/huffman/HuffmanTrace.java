package vn.edu.project.visualization.huffman;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Records the deterministic steps used to build a Huffman tree.
 * This class is independent of the Swing user interface.
 */
public final class HuffmanTrace {

    private static final int ALPHABET_SIZE = 256;

    private static final Comparator<Node> NODE_ORDER =
            Comparator.comparingLong(Node::getFrequency)
                    .thenComparingInt(Node::getMinSymbol);

    private final long[] frequencies;
    private final List<Step> steps;
    private final Node root;
    private final Map<Integer, String> codes;

    private HuffmanTrace(long[] frequencies, List<Step> steps,
                         Node root, Map<Integer, String> codes) {
        this.frequencies = frequencies.clone();
        this.steps = List.copyOf(steps);
        this.root = root;
        this.codes = Collections.unmodifiableMap(
                new LinkedHashMap<>(codes));
    }

    public static HuffmanTrace create(byte[] input) {
        if (input == null) {
            throw new NullPointerException("input");
        }

        long[] frequencies = new long[ALPHABET_SIZE];

        for (byte value : input) {
            frequencies[value & 0xFF]++;
        }

        PriorityQueue<Node> queue = new PriorityQueue<>(NODE_ORDER);

        for (int symbol = 0; symbol < ALPHABET_SIZE; symbol++) {
            if (frequencies[symbol] > 0) {
                queue.add(Node.leaf(symbol, frequencies[symbol]));
            }
        }

        List<Step> steps = new ArrayList<>();
        steps.add(new Step(
                0,
                "Khởi tạo hàng đợi ưu tiên",
                sortedSnapshot(queue),
                null,
                null,
                null
        ));

        int stepNumber = 1;

        while (queue.size() > 1) {
            Node left = queue.remove();
            Node right = queue.remove();

            long mergedFrequency =
                    Math.addExact(left.frequency, right.frequency);

            Node merged = Node.branch(
                    left,
                    right,
                    mergedFrequency,
                    Math.min(left.minSymbol, right.minSymbol)
            );

            queue.add(merged);

            steps.add(new Step(
                    stepNumber++,
                    "Ghép hai nút có tần suất nhỏ nhất",
                    sortedSnapshot(queue),
                    left,
                    right,
                    merged
            ));
        }

        Node root = queue.isEmpty() ? null : queue.remove();

        Map<Integer, String> codes = new LinkedHashMap<>();
        if (root != null) {
            buildCodes(root, "", codes);
        }

        return new HuffmanTrace(frequencies, steps, root, codes);
    }

    private static List<Node> sortedSnapshot(PriorityQueue<Node> queue) {
        List<Node> snapshot = new ArrayList<>(queue);
        snapshot.sort(NODE_ORDER);
        return List.copyOf(snapshot);
    }

    private static void buildCodes(Node node, String prefix,
                                   Map<Integer, String> codes) {
        if (node.isLeaf()) {
            // Match HuffmanEncoder: a single symbol uses code 0.
            codes.put(node.symbol, prefix.isEmpty() ? "0" : prefix);
            return;
        }

        buildCodes(node.left, prefix + "0", codes);
        buildCodes(node.right, prefix + "1", codes);
    }

    public long[] getFrequencies() {
        return frequencies.clone();
    }

    public long getFrequency(int symbol) {
        validateSymbol(symbol);
        return frequencies[symbol];
    }

    public List<Step> getSteps() {
        return steps;
    }

    public Node getRoot() {
        return root;
    }

    public Map<Integer, String> getCodes() {
        return codes;
    }

    public long getOriginalSize() {
        long total = 0;
        for (long frequency : frequencies) {
            total += frequency;
        }
        return total;
    }

    public boolean isEmpty() {
        return root == null;
    }

    private static void validateSymbol(int symbol) {
        if (symbol < 0 || symbol >= ALPHABET_SIZE) {
            throw new IllegalArgumentException(
                    "Symbol must be in range 0..255");
        }
    }

    public static final class Node {
        private final int symbol;
        private final long frequency;
        private final int minSymbol;
        private final Node left;
        private final Node right;

        private Node(int symbol, long frequency, int minSymbol,
                     Node left, Node right) {
            this.symbol = symbol;
            this.frequency = frequency;
            this.minSymbol = minSymbol;
            this.left = left;
            this.right = right;
        }

        private static Node leaf(int symbol, long frequency) {
            return new Node(symbol, frequency, symbol, null, null);
        }

        private static Node branch(Node left, Node right,
                                   long frequency, int minSymbol) {
            return new Node(-1, frequency, minSymbol, left, right);
        }

        public boolean isLeaf() {
            return left == null && right == null;
        }

        public int getSymbol() {
            return symbol;
        }

        public long getFrequency() {
            return frequency;
        }

        public int getMinSymbol() {
            return minSymbol;
        }

        public Node getLeft() {
            return left;
        }

        public Node getRight() {
            return right;
        }
    }

    public record Step(
            int number,
            String description,
            List<Node> queueSnapshot,
            Node left,
            Node right,
            Node merged
    ) {
        public Step {
            queueSnapshot = List.copyOf(queueSnapshot);
        }

        public boolean isMergeStep() {
            return merged != null;
        }
    }
}
