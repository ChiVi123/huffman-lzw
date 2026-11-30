package vn.edu.project.algorithm;

import java.util.Arrays;

/** Immutable result of Huffman encoding, before HLC container assembly. */
public final class HuffmanEncodedData {
    private final byte[] metadata;
    private final byte[] payload;
    private final long payloadBitLength;
    private final long originalSize;

    public HuffmanEncodedData(byte[] metadata, byte[] payload,
                              long payloadBitLength, long originalSize) {
        if (metadata == null || payload == null) {
            throw new NullPointerException("metadata and payload must not be null");
        }
        if (payloadBitLength < 0 || originalSize < 0) {
            throw new IllegalArgumentException("Lengths must not be negative");
        }
        this.metadata = Arrays.copyOf(metadata, metadata.length);
        this.payload = Arrays.copyOf(payload, payload.length);
        this.payloadBitLength = payloadBitLength;
        this.originalSize = originalSize;
    }

    public byte[] getMetadata() {
        return Arrays.copyOf(metadata, metadata.length);
    }

    public byte[] getPayload() {
        return Arrays.copyOf(payload, payload.length);
    }

    public long getPayloadBitLength() {
        return payloadBitLength;
    }

    public long getOriginalSize() {
        return originalSize;
    }
}
