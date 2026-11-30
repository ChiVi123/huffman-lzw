package vn.edu.project.algorithm;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class HuffmanAlgorithmTest {
    private final HuffmanEncoder encoder = new HuffmanEncoder();
    private final HuffmanDecoder decoder = new HuffmanDecoder();

    @Test
    void handlesEmptyInput() throws IOException {
        HuffmanEncodedData encoded = encoder.encode(new byte[0]);

        assertEquals(0, encoded.getOriginalSize());
        assertEquals(0, encoded.getPayloadBitLength());
        assertArrayEquals(new byte[0], encoded.getMetadata());
        assertArrayEquals(new byte[0], encoded.getPayload());
        assertArrayEquals(new byte[0], decode(encoded));
    }

    @Test
    void handlesSingleByte() throws IOException {
        assertRoundTrip(new byte[]{'A'});
    }

    @Test
    void encodesRepeatedSingleSymbolUsingZeroBits() throws IOException {
        byte[] input = "AAAAAAA".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        HuffmanEncodedData encoded = encoder.encode(input);

        assertEquals(input.length, encoded.getPayloadBitLength());
        for (byte value : encoded.getPayload()) {
            assertEquals(0, value);
        }
        assertRoundTrip(input);
    }

    @Test
    void handlesEqualFrequenciesDeterministically() throws IOException {
        byte[] input = "ABABABAB".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        HuffmanEncodedData first = encoder.encode(input);
        HuffmanEncodedData second = encoder.encode(input);

        assertArrayEquals(first.getMetadata(), second.getMetadata());
        assertArrayEquals(first.getPayload(), second.getPayload());
        assertEquals(first.getPayloadBitLength(), second.getPayloadBitLength());
        assertRoundTrip(input);
    }

    @Test
    void handlesBanana() throws IOException {
        assertRoundTrip("BANANA".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
    }

    @Test
    void handlesAllByteValues() throws IOException {
        byte[] input = new byte[256];
        for (int i = 0; i < input.length; i++) {
            input[i] = (byte) i;
        }
        assertRoundTrip(input);
    }

    @Test
    void handlesUnsignedAndRandomByteValues() throws IOException {
        byte[] input = new byte[8192];
        Random random = new Random(20261130L);
        random.nextBytes(input);
        input[0] = 0;
        input[1] = (byte) 0xFF;
        assertRoundTrip(input);
    }

    @Test
    void rejectsDuplicateSymbolsInMetadata() throws IOException {
        // Preorder leaves 0x41 and 0x41: 0 | 1 01000001 | 1 01000001.
        byte[] malformedMetadata = new byte[]{0x50, 0x50, 0x40};
        assertThrows(IOException.class, () -> decoder.decode(
                malformedMetadata, new byte[]{0}, 1, 1));
    }

    @Test
    void rejectsNonZeroPayloadPadding() throws IOException {
        HuffmanEncodedData encoded = encoder.encode(new byte[]{'A', 'B', 'A'});
        byte[] payload = encoded.getPayload();
        payload[payload.length - 1] |= 1;
        assertThrows(IOException.class, () -> decoder.decode(
                encoded.getMetadata(), payload,
                encoded.getPayloadBitLength(), encoded.getOriginalSize()));
    }

    @Test
    void rejectsTruncatedPayload() throws IOException {
        HuffmanEncodedData encoded = encoder.encode(new byte[]{'A', 'B', 'A', 'B'});
        assertThrows(IOException.class, () -> decoder.decode(
                encoded.getMetadata(), new byte[0],
                encoded.getPayloadBitLength(), encoded.getOriginalSize()));
    }

    @Test
    void rejectsWrongOriginalSize() throws IOException {
        HuffmanEncodedData encoded = encoder.encode(new byte[]{'A', 'B', 'A'});
        assertThrows(IOException.class, () -> decoder.decode(
                encoded.getMetadata(), encoded.getPayload(),
                encoded.getPayloadBitLength(), 2));
    }

    @Test
    void rejectsMetadataPaddingAndLengthErrors() throws IOException {
        HuffmanEncodedData encoded = encoder.encode(new byte[]{'A', 'B'});
        byte[] metadata = encoded.getMetadata();
        metadata[metadata.length - 1] |= 1;
        assertThrows(IOException.class, () -> decoder.decode(
                metadata, encoded.getPayload(),
                encoded.getPayloadBitLength(), encoded.getOriginalSize()));

        assertThrows(IOException.class, () -> decoder.decode(
                Arrays.copyOf(encoded.getMetadata(), encoded.getMetadata().length + 1),
                encoded.getPayload(), encoded.getPayloadBitLength(), encoded.getOriginalSize()));
    }

    private void assertRoundTrip(byte[] input) throws IOException {
        assertArrayEquals(input, decode(encoder.encode(input)));
    }

    private byte[] decode(HuffmanEncodedData encoded) throws IOException {
        return decoder.decode(encoded.getMetadata(), encoded.getPayload(),
                encoded.getPayloadBitLength(), encoded.getOriginalSize());
    }
}
