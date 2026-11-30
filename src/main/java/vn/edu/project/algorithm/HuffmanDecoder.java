package vn.edu.project.algorithm;

import vn.edu.project.codec.BitReader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Validates Huffman metadata and decodes an HLC-compatible payload. */
public final class HuffmanDecoder {
    private static final int MAX_NODES = 511;
    private static final int MAX_LEAVES = 256;

    public byte[] decode(byte[] metadata, byte[] payload,
                         long payloadBitLength, long originalSize) throws IOException {
        if (metadata == null || payload == null) {
            throw new NullPointerException("metadata and payload must not be null");
        }
        if (payloadBitLength < 0 || originalSize < 0) {
            throw new IllegalArgumentException("Lengths must not be negative");
        }
        if (originalSize > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Output exceeds Java byte[] capacity");
        }

        if (originalSize == 0) {
            if (metadata.length != 0 || payload.length != 0 || payloadBitLength != 0) {
                throw new IOException("Empty input must have empty metadata and payload");
            }
            return new byte[0];
        }
        if (metadata.length == 0 || payloadBitLength == 0) {
            throw new IOException("Non-empty input requires a Huffman tree and payload");
        }

        MetadataReader metadataReader = new MetadataReader(metadata);
        boolean[] seenSymbols = new boolean[256];
        int[] nodeCount = {0};
        int[] leafCount = {0};
        Node root = readTree(metadataReader, seenSymbols, nodeCount, leafCount, 0);

        long expectedMetadataBits = 10L * leafCount[0] - 1;
        int expectedMetadataBytes = (int) ((expectedMetadataBits + 7) / 8);
        if (leafCount[0] < 1 || leafCount[0] > MAX_LEAVES
                || nodeCount[0] != 2 * leafCount[0] - 1
                || metadata.length != expectedMetadataBytes
                || metadataReader.getBitsRead() != expectedMetadataBits) {
            throw new IOException("Invalid Huffman metadata length or tree structure");
        }
        metadataReader.validateZeroPadding(expectedMetadataBits);

        ByteArrayOutputStream output = new ByteArrayOutputStream((int) originalSize);
        try (BitReader reader = new BitReader(
                new ByteArrayInputStream(payload), payloadBitLength)) {
            if (root.isLeaf()) {
                if (payloadBitLength != originalSize) {
                    throw new IOException("Single-symbol payload must contain one bit per byte");
                }
                for (long i = 0; i < payloadBitLength; i++) {
                    if (reader.readBit() != 0) {
                        throw new IOException("Single-symbol Huffman code must be zero");
                    }
                    output.write(root.symbol);
                }
            } else {
                Node current = root;
                while (output.size() < originalSize) {
                    int bit = reader.readBit();
                    current = bit == 0 ? current.left : current.right;
                    if (current == null) {
                        throw new IOException("Payload traverses a missing Huffman branch");
                    }
                    if (current.isLeaf()) {
                        output.write(current.symbol);
                        current = root;
                    }
                }
                if (current != root) {
                    throw new IOException("Payload ends in the middle of a Huffman code");
                }
            }

            if (reader.getRemainingBits() != 0) {
                throw new IOException("Meaningful payload bits remain after original size reached");
            }
            reader.finish();
        }
        return output.toByteArray();
    }

    private Node readTree(MetadataReader reader, boolean[] seenSymbols,
                          int[] nodeCount, int[] leafCount, int depth) throws IOException {
        if (depth > 255 || ++nodeCount[0] > MAX_NODES) {
            throw new IOException("Huffman tree exceeds structural limits");
        }
        int marker = reader.readBit();
        if (marker == 1) {
            int symbol = reader.readBits(8);
            if (seenSymbols[symbol]) {
                throw new IOException("Duplicate symbol in Huffman tree");
            }
            seenSymbols[symbol] = true;
            leafCount[0]++;
            if (leafCount[0] > MAX_LEAVES) {
                throw new IOException("Too many leaves in Huffman tree");
            }
            return Node.leaf(symbol);
        }
        Node left = readTree(reader, seenSymbols, nodeCount, leafCount, depth + 1);
        Node right = readTree(reader, seenSymbols, nodeCount, leafCount, depth + 1);
        return Node.branch(left, right);
    }

    private static final class MetadataReader {
        private final byte[] data;
        private int bitPosition;

        private MetadataReader(byte[] data) {
            this.data = data;
        }

        private int readBit() throws IOException {
            if (bitPosition >= data.length * 8L) {
                throw new IOException("Truncated Huffman metadata");
            }
            int value = (data[bitPosition >>> 3] >>> (7 - (bitPosition & 7))) & 1;
            bitPosition++;
            return value;
        }

        private int readBits(int count) throws IOException {
            int value = 0;
            for (int i = 0; i < count; i++) {
                value = (value << 1) | readBit();
            }
            return value;
        }

        private long getBitsRead() {
            return bitPosition;
        }

        private void validateZeroPadding(long meaningfulBits) throws IOException {
            for (long bit = meaningfulBits; bit < data.length * 8L; bit++) {
                int value = (data[(int) (bit >>> 3)] >>> (7 - (int) (bit & 7))) & 1;
                if (value != 0) {
                    throw new IOException("Non-zero padding bits in Huffman metadata");
                }
            }
        }
    }

    private static final class Node {
        private final int symbol;
        private final Node left;
        private final Node right;

        private Node(int symbol, Node left, Node right) {
            this.symbol = symbol;
            this.left = left;
            this.right = right;
        }

        private static Node leaf(int symbol) {
            return new Node(symbol, null, null);
        }

        private static Node branch(Node left, Node right) {
            return new Node(-1, left, right);
        }

        private boolean isLeaf() {
            return left == null && right == null;
        }
    }
}
