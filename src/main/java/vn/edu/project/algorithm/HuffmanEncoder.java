package vn.edu.project.algorithm;

import vn.edu.project.codec.BitWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/** Builds the deterministic Huffman tree and emits HLC-compatible metadata/payload. */
public final class HuffmanEncoder {
    private static final int ALPHABET_SIZE = 256;

    public HuffmanEncodedData encode(byte[] input) throws IOException {
        if (input == null) {
            throw new NullPointerException("input");
        }
        if (input.length == 0) {
            return new HuffmanEncodedData(new byte[0], new byte[0], 0, 0);
        }

        long[] frequencies = new long[ALPHABET_SIZE];
        for (byte value : input) {
            frequencies[value & 0xFF]++;
        }

        Node root = buildTree(frequencies);
        boolean[][] codes = new boolean[ALPHABET_SIZE][];
        buildCodes(root, new boolean[ALPHABET_SIZE - 1], 0, codes);

        ByteArrayOutputStream metadataBytes = new ByteArrayOutputStream();
        try (BitWriter writer = new BitWriter(metadataBytes)) {
            writeTree(root, writer);
        }

        ByteArrayOutputStream payloadBytes = new ByteArrayOutputStream();
        long payloadBitLength = 0;
        try (BitWriter writer = new BitWriter(payloadBytes)) {
            for (byte value : input) {
                boolean[] code = codes[value & 0xFF];
                for (boolean bit : code) {
                    writer.writeBit(bit ? 1 : 0);
                }
                payloadBitLength = Math.addExact(payloadBitLength, code.length);
            }
            if (writer.getBitCount() != payloadBitLength) {
                throw new IllegalStateException("Huffman payload bit count mismatch");
            }
        }

        return new HuffmanEncodedData(metadataBytes.toByteArray(),
                payloadBytes.toByteArray(), payloadBitLength, input.length);
    }

    private Node buildTree(long[] frequencies) {
        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingLong((Node node) -> node.frequency)
                        .thenComparingInt(node -> node.minSymbol));

        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            if (frequencies[symbol] > 0) {
                queue.add(Node.leaf(symbol, frequencies[symbol]));
            }
        }

        while (queue.size() > 1) {
            Node left = queue.remove();
            Node right = queue.remove();
            long frequency = Math.addExact(left.frequency, right.frequency);
            queue.add(Node.branch(left, right, frequency,
                    Math.min(left.minSymbol, right.minSymbol)));
        }
        return queue.remove();
    }

    private void buildCodes(Node node, boolean[] path, int depth, boolean[][] codes) {
        if (node.isLeaf()) {
            // A one-symbol alphabet is explicitly encoded as the one-bit code 0.
            codes[node.symbol] = depth == 0
                    ? new boolean[]{false}
                    : Arrays.copyOf(path, depth);
            return;
        }
        path[depth] = false;
        buildCodes(node.left, path, depth + 1, codes);
        path[depth] = true;
        buildCodes(node.right, path, depth + 1, codes);
    }

    private void writeTree(Node node, BitWriter writer) throws IOException {
        if (node.isLeaf()) {
            writer.writeBit(1);
            writer.writeBits(node.symbol, 8);
            return;
        }
        writer.writeBit(0);
        writeTree(node.left, writer);
        writeTree(node.right, writer);
    }

    private static final class Node {
        private final int symbol;
        private final long frequency;
        private final int minSymbol;
        private final Node left;
        private final Node right;

        private Node(int symbol, long frequency, int minSymbol, Node left, Node right) {
            this.symbol = symbol;
            this.frequency = frequency;
            this.minSymbol = minSymbol;
            this.left = left;
            this.right = right;
        }

        private static Node leaf(int symbol, long frequency) {
            return new Node(symbol, frequency, symbol, null, null);
        }

        private static Node branch(Node left, Node right, long frequency, int minSymbol) {
            return new Node(-1, frequency, minSymbol, left, right);
        }

        private boolean isLeaf() {
            return left == null && right == null;
        }
    }
}
