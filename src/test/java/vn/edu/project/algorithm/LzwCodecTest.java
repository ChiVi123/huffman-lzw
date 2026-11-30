package vn.edu.project.algorithm;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class LzwCodecTest {
    private final LzwEncoder encoder = new LzwEncoder();
    private final LzwDecoder decoder = new LzwDecoder();

    @Test
    void roundTripsRequiredRepresentativeInputs() throws IOException {
        assertRoundTrip(new byte[0]);
        assertRoundTrip(new byte[]{0x41});
        assertRoundTrip("AAAAAAA".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        assertRoundTrip("TOBEORNOTTOBEORTOBEORNOT".getBytes(
                java.nio.charset.StandardCharsets.US_ASCII));

        byte[] allBytes = new byte[256];
        for (int i = 0; i < allBytes.length; i++) {
            allBytes[i] = (byte) i;
        }
        assertRoundTrip(allBytes);
        assertRoundTrip(new byte[]{0x00, (byte) 0x80, (byte) 0xFF,
                0x00, (byte) 0x80, (byte) 0xFF});

        byte[] random = new byte[180_000];
        new Random(20261130L).nextBytes(random);
        assertRoundTrip(random);
    }

    @Test
    void emptyInputEmitsOnlyEoiAndUsesTwelveBits() throws IOException {
        LzwEncodedData encoded = encoder.encode(new byte[0]);
        assertEquals(12, encoded.getPayloadBitLength());
        assertEquals(2, encoded.getPayload().length);
        assertArrayEquals(new byte[0], decoder.decode(encoded.getPayload(),
                encoded.getPayloadBitLength(), 0));
    }

    @Test
    void rejectsMissingEoiInvalidFirstCodeAndInvalidDictionaryCode() throws IOException {
        LzwEncodedData encoded = encoder.encode(new byte[]{'A'});
        assertThrows(IOException.class, () -> decoder.decode(encoded.getPayload(),
                encoded.getPayloadBitLength() - 12, 1));

        byte[] invalidFirst = packCodes(300, 256);
        assertThrows(IOException.class, () -> decoder.decode(invalidFirst, 24, 1));

        byte[] invalidDynamic = packCodes('A', 300, 256);
        assertThrows(IOException.class, () -> decoder.decode(invalidDynamic, 36, 2));
    }

    @Test
    void rejectsOutputSizeMismatchAndNonZeroPadding() throws IOException {
        LzwEncodedData encoded = encoder.encode(new byte[0]);
        assertThrows(IOException.class, () -> decoder.decode(encoded.getPayload(),
                encoded.getPayloadBitLength(), 1));

        byte[] badPadding = encoded.getPayload();
        badPadding[badPadding.length - 1] |= 1;
        assertThrows(IOException.class, () -> decoder.decode(badPadding,
                encoded.getPayloadBitLength(), 0));
    }

    private void assertRoundTrip(byte[] input) throws IOException {
        LzwEncodedData encoded = encoder.encode(input);
        assertEquals(input.length, encoded.getOriginalSize());
        assertEquals(0, encoded.getPayloadBitLength() % 12);
        assertArrayEquals(input, decoder.decode(encoded.getPayload(),
                encoded.getPayloadBitLength(), encoded.getOriginalSize()));
    }

    private byte[] packCodes(int... codes) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (vn.edu.project.codec.BitWriter writer =
                     new vn.edu.project.codec.BitWriter(output)) {
            for (int code : codes) {
                writer.writeBits(code, 12);
            }
        }
        return output.toByteArray();
    }
}
