package vn.edu.project.codec;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * Writes bits to an output stream in MSB-first order.
 *
 * <p>Only the lowest {@code bitCount} bits of {@code value} are written,
 * with the most significant of those bits written first.</p>
 */
public final class BitWriter implements AutoCloseable {
    private final OutputStream output;
    private int currentByte;
    private int bitsInCurrentByte;
    private long bitCount;
    private boolean finished;
    private boolean closed;

    public BitWriter(OutputStream output) {
        this.output = Objects.requireNonNull(output, "output");
    }

    public void writeBit(int bit) throws IOException {
        ensureWritable();
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("bit must be 0 or 1");
        }

        currentByte = (currentByte << 1) | bit;
        bitsInCurrentByte++;
        bitCount++;

        if (bitsInCurrentByte == 8) {
            output.write(currentByte);
            currentByte = 0;
            bitsInCurrentByte = 0;
        }
    }

    /**
     * Writes the lowest {@code bitCount} bits of value, MSB first.
     * A count of zero writes nothing; a count of 32 writes all int bits.
     */
    public void writeBits(int value, int bitCount) throws IOException {
        ensureWritable();
        if (bitCount < 0 || bitCount > 32) {
            throw new IllegalArgumentException("bitCount must be between 0 and 32");
        }

        for (int shift = bitCount - 1; shift >= 0; shift--) {
            writeBit((value >>> shift) & 1);
        }
    }

    public long getBitCount() {
        return bitCount;
    }

    /**
     * Completes the payload by padding the final byte with zero bits.
     * This method does not close the underlying stream and is idempotent.
     */
    public void finish() throws IOException {
        ensureNotClosed();
        if (finished) {
            return;
        }

        if (bitsInCurrentByte > 0) {
            currentByte <<= (8 - bitsInCurrentByte);
            output.write(currentByte);
            currentByte = 0;
            bitsInCurrentByte = 0;
        }
        output.flush();
        finished = true;
    }

    @Override
    public void close() throws IOException {
        if (closed) {
            return;
        }
        try {
            finish();
        } finally {
            closed = true;
            output.close();
        }
    }

    private void ensureWritable() {
        ensureNotClosed();
        if (finished) {
            throw new IllegalStateException("BitWriter has already been finished");
        }
    }

    private void ensureNotClosed() {
        if (closed) {
            throw new IllegalStateException("BitWriter is closed");
        }
    }
}
