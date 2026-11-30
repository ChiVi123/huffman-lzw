package vn.edu.project.algorithm;

import java.util.Arrays;

/** Immutable result of LZW encoding before HLC container assembly. */
public final class LzwEncodedData {
    private final byte[] payload;
    private final long payloadBitLength;
    private final long originalSize;

    public LzwEncodedData(byte[] payload, long payloadBitLength, long originalSize) {
        if (payload == null) {
            throw new NullPointerException("payload");
        }
        if (payloadBitLength < 0 || originalSize < 0) {
            throw new IllegalArgumentException("Lengths must not be negative");
        }
        this.payload = Arrays.copyOf(payload, payload.length);
        this.payloadBitLength = payloadBitLength;
        this.originalSize = originalSize;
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
