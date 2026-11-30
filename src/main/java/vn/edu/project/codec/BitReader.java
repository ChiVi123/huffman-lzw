package vn.edu.project.codec;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Reads a bit-limited payload from an input stream in MSB-first order.
 *
 * <p>The supplied bit length excludes the zero padding bits in the last byte.
 * Call {@link #finish()} after decoding to validate exact consumption,
 * zero padding, and the absence of trailing bytes.</p>
 */
public final class BitReader implements AutoCloseable {
    private final InputStream input;
    private final long bitLength;
    private long bitsRead;
    private long bytesRead;
    private int currentByte;
    private int bitsRemainingInCurrentByte;
    private boolean closed;
    private boolean finished;

    public BitReader(InputStream input, long bitLength) {
        this.input = Objects.requireNonNull(input, "input");
        if (bitLength < 0) {
            throw new IllegalArgumentException("bitLength must not be negative");
        }
        this.bitLength = bitLength;
    }

    public int readBit() throws IOException {
        ensureReadable();
        if (bitsRead >= bitLength) {
            throw new IllegalStateException("No meaningful bits remaining");
        }

        if (bitsRemainingInCurrentByte == 0) {
            int next = input.read();
            if (next < 0) {
                throw new IOException("Unexpected EOF while reading payload bits");
            }
            currentByte = next;
            bitsRemainingInCurrentByte = 8;
            bytesRead++;
        }

        int bit = (currentByte >>> (bitsRemainingInCurrentByte - 1)) & 1;
        bitsRemainingInCurrentByte--;
        bitsRead++;
        return bit;
    }

    /**
     * Reads between 0 and 32 bits and returns their bit pattern in an int.
     * For 32 bits, the returned int may be negative.
     */
    public int readBits(int bitCount) throws IOException {
        ensureReadable();
        if (bitCount < 0 || bitCount > 32) {
            throw new IllegalArgumentException("bitCount must be between 0 and 32");
        }
        if (bitCount > getRemainingBits()) {
            throw new IllegalStateException("Requested more bits than remain in payload");
        }

        int value = 0;
        for (int i = 0; i < bitCount; i++) {
            value = (value << 1) | readBit();
        }
        return value;
    }

    public long getBitsRead() {
        return bitsRead;
    }

    public long getRemainingBits() {
        return bitLength - bitsRead;
    }

    /**
     * Validates exact bit consumption, zero padding, and no trailing bytes.
     */
    public void finish() throws IOException {
        ensureNotClosed();
        if (finished) {
            return;
        }
        if (bitsRead != bitLength) {
            throw new IOException("Payload not fully consumed: " + getRemainingBits()
                    + " meaningful bits remain");
        }

        if (bitsRemainingInCurrentByte > 0) {
            int paddingMask = (1 << bitsRemainingInCurrentByte) - 1;
            if ((currentByte & paddingMask) != 0) {
                throw new IOException("Non-zero padding bits at end of payload");
            }
        }

        if (input.read() != -1) {
            throw new IOException("Trailing bytes after declared payload");
        }
        finished = true;
    }

    @Override
    public void close() throws IOException {
        if (closed) {
            return;
        }
        closed = true;
        input.close();
    }

    private void ensureReadable() {
        ensureNotClosed();
        if (finished) {
            throw new IllegalStateException("BitReader has already been finished");
        }
    }

    private void ensureNotClosed() {
        if (closed) {
            throw new IllegalStateException("BitReader is closed");
        }
    }
}
