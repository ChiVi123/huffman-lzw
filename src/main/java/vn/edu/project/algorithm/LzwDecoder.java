package vn.edu.project.algorithm;

import vn.edu.project.codec.BitReader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Validating fixed-width 12-bit LZW decoder for HLC v1 payloads. */
public final class LzwDecoder {
    private static final int EOI = 256;
    private static final int FIRST_DYNAMIC_CODE = 257;
    private static final int MAX_CODE = 4095;
    private static final int CODE_WIDTH = 12;
    private static final int DICTIONARY_SIZE = 4096;

    public byte[] decode(byte[] payload, long payloadBitLength,
                         long originalSize) throws IOException {
        if (payload == null) {
            throw new NullPointerException("payload");
        }
        if (payloadBitLength < CODE_WIDTH || payloadBitLength % CODE_WIDTH != 0) {
            throw new IOException("LZW payload bit length must be a positive multiple of 12");
        }
        if (originalSize < 0 || originalSize > Integer.MAX_VALUE) {
            throw new IOException("LZW original size exceeds supported Java limits");
        }
        long expectedPayloadBytes = payloadBitLength / 8
                + (payloadBitLength % 8 == 0 ? 0 : 1);
        if (expectedPayloadBytes != payload.length) {
            throw new IOException("LZW payload byte length does not match bit length");
        }

        int[] prefix = new int[DICTIONARY_SIZE];
        byte[] suffix = new byte[DICTIONARY_SIZE];
        byte[] stack = new byte[DICTIONARY_SIZE];
        ByteArrayOutputStream output = new ByteArrayOutputStream((int) originalSize);
        int nextCode = FIRST_DYNAMIC_CODE;

        try (BitReader reader = new BitReader(
                new ByteArrayInputStream(payload), payloadBitLength)) {
            int firstCode = reader.readBits(CODE_WIDTH);
            if (firstCode == EOI) {
                if (originalSize != 0) {
                    throw new IOException("LZW EOI encountered before declared output size");
                }
                reader.finish();
                return new byte[0];
            }
            if (firstCode < 0 || firstCode > 255) {
                throw new IOException("First LZW code must be a literal byte");
            }

            output.write(firstCode);
            int previousCode = firstCode;
            int previousFirstByte = firstCode;
            boolean foundEoi = false;

            while (reader.getRemainingBits() >= CODE_WIDTH) {
                int code = reader.readBits(CODE_WIDTH);
                if (code == EOI) {
                    foundEoi = true;
                    break;
                }

                int phraseFirstByte;
                int phraseLength;
                boolean specialCase = code == nextCode && nextCode < DICTIONARY_SIZE;

                if (code < nextCode && (code <= 255
                        || (code >= FIRST_DYNAMIC_CODE && code < nextCode))) {
                    phraseLength = expand(code, nextCode, prefix, suffix, stack);
                    phraseFirstByte = stack[phraseLength - 1] & 0xFF;
                    ensureOutputCapacity(output.size(), phraseLength, originalSize);
                    for (int i = phraseLength - 1; i >= 0; i--) {
                        output.write(stack[i] & 0xFF);
                    }
                } else if (specialCase) {
                    phraseLength = expandedPreviousLength(previousCode, nextCode,
                            prefix, suffix, stack);
                    phraseFirstByte = previousFirstByte;
                    ensureOutputCapacity(output.size(), phraseLength + 1L, originalSize);
                    for (int i = phraseLength - 1; i >= 0; i--) {
                        output.write(stack[i] & 0xFF);
                    }
                    output.write(previousFirstByte);
                } else {
                    throw new IOException("Invalid or unassigned LZW code: " + code);
                }

                if (nextCode < DICTIONARY_SIZE) {
                    prefix[nextCode] = previousCode;
                    suffix[nextCode] = (byte) phraseFirstByte;
                    nextCode++;
                }
                previousCode = specialCase ? nextCode - 1 : code;
                previousFirstByte = phraseFirstByte;
            }

            if (!foundEoi) {
                throw new IOException("LZW payload is missing the EOI code");
            }
            if (reader.getRemainingBits() != 0) {
                throw new IOException("LZW codes found after EOI");
            }
            if (output.size() != originalSize) {
                throw new IOException("LZW decoded size does not match Original Size");
            }
            reader.finish();
        }
        return output.toByteArray();
    }

    private static int expand(int code, int nextCode, int[] prefix,
                              byte[] suffix, byte[] stack) throws IOException {
        int length = 0;
        int current = code;
        int steps = 0;
        while (current >= FIRST_DYNAMIC_CODE) {
            if (current >= nextCode || current > MAX_CODE || ++steps > MAX_CODE) {
                throw new IOException("Invalid LZW dictionary chain");
            }
            if (length >= stack.length) {
                throw new IOException("LZW phrase exceeds dictionary limits");
            }
            stack[length++] = suffix[current];
            current = prefix[current];
        }
        if (current < 0 || current > 255 || length >= stack.length) {
            throw new IOException("Invalid LZW literal in dictionary chain");
        }
        stack[length++] = (byte) current;
        return length;
    }

    private static int expandedPreviousLength(int previousCode, int nextCode,
                                               int[] prefix, byte[] suffix,
                                               byte[] stack) throws IOException {
        return expand(previousCode, nextCode, prefix, suffix, stack);
    }

    private static void ensureOutputCapacity(int currentSize, long phraseLength,
                                             long originalSize) throws IOException {
        if (phraseLength > originalSize - currentSize) {
            throw new IOException("LZW output exceeds declared Original Size");
        }
    }
}
