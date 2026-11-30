package vn.edu.project.codec;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class HlcFileCodecTest {
    private final HlcFileCodec codec = new HlcFileCodec();

    @Test
    void roundTripsEmptyAndRepresentativeInputs() throws IOException {
        assertArrayEquals(new byte[0], codec.decode(codec.encodeHuffman(new byte[0])));
        assertRoundTrip(new byte[]{'A'});
        assertRoundTrip("BANANA".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        byte[] random = new byte[32_768];
        new Random(20261130L).nextBytes(random);
        assertRoundTrip(random);
    }

    @Test
    void writesVersionOneHeaderInBigEndianOrder() throws IOException {
        byte[] file = codec.encodeHuffman(new byte[]{'A', 'B', 'A'});
        ByteBuffer header = ByteBuffer.wrap(file).order(ByteOrder.BIG_ENDIAN);
        assertEquals("HLC1", new String(Arrays.copyOfRange(file, 0, 4),
                java.nio.charset.StandardCharsets.US_ASCII));
        assertEquals(1, Byte.toUnsignedInt(header.get(4)));
        assertEquals(1, Byte.toUnsignedInt(header.get(5)));
        assertEquals(0, Short.toUnsignedInt(header.getShort(6)));
        assertEquals(3L, header.getLong(8));
    }

    @Test
    void rejectsBadMagicFlagsVersionAndTrailingBytes() throws IOException {
        byte[] valid = codec.encodeHuffman(new byte[]{'A', 'B'});

        byte[] badMagic = valid.clone();
        badMagic[0] = 'X';
        assertThrows(IOException.class, () -> codec.decode(badMagic));

        byte[] badVersion = valid.clone();
        badVersion[4] = 2;
        assertThrows(IOException.class, () -> codec.decode(badVersion));

        byte[] badFlags = valid.clone();
        badFlags[7] = 1;
        assertThrows(IOException.class, () -> codec.decode(badFlags));

        byte[] trailing = Arrays.copyOf(valid, valid.length + 1);
        assertThrows(IOException.class, () -> codec.decode(trailing));
    }

    @Test
    void rejectsTruncationAndCrcMismatch() throws IOException {
        byte[] valid = codec.encodeHuffman("CRC check".getBytes(
                java.nio.charset.StandardCharsets.US_ASCII));
        assertThrows(IOException.class,
                () -> codec.decode(Arrays.copyOf(valid, valid.length - 1)));

        byte[] corrupted = valid.clone();
        corrupted[28] ^= 1;
        assertThrows(IOException.class, () -> codec.decode(corrupted));
    }

    @Test
    void rejectsUnsupportedAlgorithmAndNegativeSignedLengths() throws IOException {
        byte[] valid = codec.encodeHuffman(new byte[]{'A'});
        byte[] lzw = valid.clone();
        lzw[5] = 2;
        assertThrows(IOException.class, () -> codec.decode(lzw));

        byte[] negativeSize = valid.clone();
        negativeSize[8] = (byte) 0x80;
        assertThrows(IOException.class, () -> codec.decode(negativeSize));
    }

    private void assertRoundTrip(byte[] input) throws IOException {
        assertArrayEquals(input, codec.decode(codec.encodeHuffman(input)));
    }
}
