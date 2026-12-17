package vn.edu.project.visualization.huffman;

import org.junit.jupiter.api.Test;
import vn.edu.project.algorithm.HuffmanEncodedData;
import vn.edu.project.algorithm.HuffmanEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HuffmanTraceTest {

    private final HuffmanEncoder encoder = new HuffmanEncoder();

    @Test
    void handlesEmptyInput() {
        HuffmanTrace trace = HuffmanTrace.create(new byte[0]);

        assertTrue(trace.isEmpty());
        assertNull(trace.getRoot());
        assertEquals(0, trace.getOriginalSize());
        assertTrue(trace.getSteps().isEmpty() == false);
        assertEquals(1, trace.getSteps().size());
        assertTrue(trace.getCodes().isEmpty());
    }

    @Test
    void handlesSingleSymbol() {
        byte[] input = "AAAAAAA".getBytes(StandardCharsets.US_ASCII);
        HuffmanTrace trace = HuffmanTrace.create(input);

        assertEquals(7, trace.getFrequency('A'));
        assertEquals(7, trace.getRoot().getFrequency());
        assertEquals(Map.of((int) 'A', "0"), trace.getCodes());
        assertEquals(1, trace.getSteps().size());
    }

    @Test
    void buildsExpectedTreeForEqualFrequencies() {
        byte[] input = "ABCD".getBytes(StandardCharsets.US_ASCII);
        HuffmanTrace trace = HuffmanTrace.create(input);

        assertEquals("00", trace.getCodes().get((int) 'A'));
        assertEquals("01", trace.getCodes().get((int) 'B'));
        assertEquals("10", trace.getCodes().get((int) 'C'));
        assertEquals("11", trace.getCodes().get((int) 'D'));

        assertEquals(4, trace.getSteps().size());
        assertEquals(3, trace.getSteps().stream()
                .filter(HuffmanTrace.Step::isMergeStep)
                .count());
    }

    @Test
    void followsFrequencyThenMinimumSymbolOrdering() {
        byte[] input = "AAABBC".getBytes(StandardCharsets.US_ASCII);
        HuffmanTrace trace = HuffmanTrace.create(input);

        HuffmanTrace.Step firstMerge = trace.getSteps().get(1);

        assertEquals('C', firstMerge.left().getSymbol());
        assertEquals('B', firstMerge.right().getSymbol());
        assertEquals(3, firstMerge.merged().getFrequency());
    }

    @Test
    void generatedCodesMatchEncoderPayloadBitLength() throws IOException {
        byte[] input = "BANANA BANDANA".getBytes(StandardCharsets.US_ASCII);

        HuffmanTrace trace = HuffmanTrace.create(input);
        HuffmanEncodedData encoded = encoder.encode(input);

        long expectedBitLength = 0;
        for (Map.Entry<Integer, String> entry : trace.getCodes().entrySet()) {
            expectedBitLength += trace.getFrequency(entry.getKey())
                    * entry.getValue().length();
        }

        assertEquals(encoded.getPayloadBitLength(), expectedBitLength);
        assertEquals(input.length, trace.getOriginalSize());
    }

    @Test
    void generatedCodesArePrefixFree() {
        byte[] input = "ABRACADABRA".getBytes(StandardCharsets.US_ASCII);
        Map<Integer, String> codes = HuffmanTrace.create(input).getCodes();

        for (String first : codes.values()) {
            for (String second : codes.values()) {
                if (!first.equals(second)) {
                    assertFalse(second.startsWith(first));
                }
            }
        }
    }

    @Test
    void handlesAllByteValues() {
        byte[] input = new byte[256];
        for (int i = 0; i < input.length; i++) {
            input[i] = (byte) i;
        }

        HuffmanTrace trace = HuffmanTrace.create(input);

        assertEquals(256, trace.getCodes().size());
        assertEquals(256, trace.getOriginalSize());
        assertEquals(255, trace.getSteps().size() - 1);
    }

    @Test
    void rejectsNullInput() {
        assertThrows(NullPointerException.class,
                () -> HuffmanTrace.create(null));
    }
}
