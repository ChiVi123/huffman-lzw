package vn.edu.project.algorithm;

import vn.edu.project.codec.BitWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Fixed-width 12-bit LZW encoder with EOI and a frozen full dictionary. */
public final class LzwEncoder {
    private static final int EOI = 256;
    private static final int FIRST_DYNAMIC_CODE = 257;
    private static final int MAX_CODE = 4095;
    private static final int CODE_WIDTH = 12;

    public LzwEncodedData encode(byte[] input) throws IOException {
        if (input == null) {
            throw new NullPointerException("input");
        }

        Map<Long, Integer> dictionary = new HashMap<>();
        int nextCode = FIRST_DYNAMIC_CODE;
        ByteArrayOutputStream payload = new ByteArrayOutputStream();

        try (BitWriter writer = new BitWriter(payload)) {
            if (input.length == 0) {
                writer.writeBits(EOI, CODE_WIDTH);
            } else {
                int prefixCode = input[0] & 0xFF;
                for (int i = 1; i < input.length; i++) {
                    int nextByte = input[i] & 0xFF;
                    long key = (((long) prefixCode) << 8) | nextByte;
                    Integer combinedCode = dictionary.get(key);
                    if (combinedCode != null) {
                        prefixCode = combinedCode;
                    } else {
                        writer.writeBits(prefixCode, CODE_WIDTH);
                        if (nextCode <= MAX_CODE) {
                            dictionary.put(key, nextCode++);
                        }
                        prefixCode = nextByte;
                    }
                }
                writer.writeBits(prefixCode, CODE_WIDTH);
                writer.writeBits(EOI, CODE_WIDTH);
            }
            long bitLength = writer.getBitCount();
            writer.finish();
            return new LzwEncodedData(payload.toByteArray(), bitLength, input.length);
        }
    }
}
