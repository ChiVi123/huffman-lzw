package vn.edu.project.visualization.lzw;

import org.junit.jupiter.api.Test;
import vn.edu.project.algorithm.LzwEncodedData;
import vn.edu.project.algorithm.LzwEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class LzwTraceTest {

    private final LzwEncoder encoder = new LzwEncoder();

    @Test
    void handlesEmptyInput() throws IOException {
        LzwTrace trace = LzwTrace.create(new byte[0]);
        LzwEncodedData encoded = encoder.encode(new byte[0]);

        assertEquals(List.of(256), trace.getEmittedCodes());
        assertEquals(12, trace.getPayloadBitLength());
        assertEquals(encoded.getPayloadBitLength(),
                trace.getPayloadBitLength());
        assertEquals(0, trace.getOriginalSize());
    }

    @Test
    void handlesSingleByte() throws IOException {
        byte[] input = new byte[]{'A'};
        LzwTrace trace = LzwTrace.create(input);

        assertEquals(List.of((int) 'A', 256), trace.getEmittedCodes());
        assertEquals(24, trace.getPayloadBitLength());
        assertEquals(0, trace.getDictionaryEntries().size());
    }

    @Test
    void matchesEncoderForBanana() throws IOException {
        assertMatchesEncoder(
                "BANANA".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void handlesRepeatedPatterns() throws IOException {
        assertMatchesEncoder(
                "ABABABAABABABAABABABA".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void handlesAllByteValues() throws IOException {
        byte[] input = new byte[256];
        for (int i = 0; i < input.length; i++) {
            input[i] = (byte) i;
        }

        assertMatchesEncoder(input);
    }

    @Test
    void handlesRandomInputAndDictionaryGrowth() throws IOException {
        byte[] input = new byte[8192];
        new Random(20261217L).nextBytes(input);

        assertMatchesEncoder(input);
    }

    @Test
    void freezesDictionaryAtMaximumCode() throws IOException {
        byte[] input = new byte[20000];
        new Random(20261217L).nextBytes(input);

        LzwTrace trace = LzwTrace.create(input);

        assertTrue(trace.isDictionaryFull());
        assertEquals(4095,
                trace.getDictionaryEntries()
                        .get(trace.getDictionaryEntries().size() - 1)
                        .code());

        assertMatchesEncoder(input);
    }

    @Test
    void dictionaryCodesAreSequential() {
        byte[] input = "ABABABA".getBytes(StandardCharsets.US_ASCII);
        List<LzwTrace.DictionaryEntry> entries =
                LzwTrace.create(input).getDictionaryEntries();

        for (int i = 0; i < entries.size(); i++) {
            assertEquals(257 + i, entries.get(i).code());
        }
    }

    @Test
    void includesFinalPrefixAndEoi() {
        LzwTrace trace = LzwTrace.create(
                "ABC".getBytes(StandardCharsets.US_ASCII));

        List<LzwTrace.Step> steps = trace.getSteps();

        assertEquals(LzwTrace.Action.EMIT_FINAL_PREFIX,
                steps.get(steps.size() - 2).action());
        assertEquals(LzwTrace.Action.EMIT_EOI,
                steps.get(steps.size() - 1).action());
    }

    @Test
    void rejectsNullInput() {
        assertThrows(NullPointerException.class,
                () -> LzwTrace.create(null));
    }

    private void assertMatchesEncoder(byte[] input) throws IOException {
        LzwTrace trace = LzwTrace.create(input);
        LzwEncodedData encoded = encoder.encode(input);

        assertEquals(encoded.getPayloadBitLength(),
                trace.getPayloadBitLength());

        assertEquals(readCodes(encoded),
                trace.getEmittedCodes());
    }

    private List<Integer> readCodes(LzwEncodedData encoded) {
        byte[] payload = encoded.getPayload();
        long bitLength = encoded.getPayloadBitLength();

        assertEquals(0, bitLength % 12);

        List<Integer> codes = new java.util.ArrayList<>();

        for (long position = 0; position < bitLength; position += 12) {
            int code = 0;

            for (int bit = 0; bit < 12; bit++) {
                long bitPosition = position + bit;
                int value = (payload[(int) (bitPosition / 8)]
                        >>> (7 - (int) (bitPosition % 8))) & 1;
                code = (code << 1) | value;
            }

            codes.add(code);
        }

        return codes;
    }
}
