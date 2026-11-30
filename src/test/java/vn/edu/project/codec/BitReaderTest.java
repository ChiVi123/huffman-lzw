package vn.edu.project.codec;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BitReaderTest {
    @Test
    void readsEmptyPayload() throws IOException {
        BitReader reader = new BitReader(new ByteArrayInputStream(new byte[0]), 0);

        assertEquals(0, reader.getRemainingBits());
        reader.finish();
    }

    @Test
    void readsByteInMsbFirstOrder() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAA}), 8);

        assertEquals(0xAA, reader.readBits(8));
        assertEquals(8, reader.getBitsRead());
        reader.finish();
    }

    @Test
    void readsMultipleBytesInOrder() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{0x12, 0x34}), 16);

        assertEquals(0x1234, reader.readBits(16));
        reader.finish();
    }

    @Test
    void readsTwelveBitValue() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAB, (byte) 0xC0}), 12);

        assertEquals(0xABC, reader.readBits(12));
        reader.finish();
    }

    @Test
    void readsConsecutiveTwelveBitCodesWithoutAlignment() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{0x00, 0x10, 0x00, 0x20}), 24);

        assertEquals(1, reader.readBits(12));
        assertEquals(2, reader.readBits(12));
        reader.finish();
    }

    @Test
    void acceptsZeroPadding() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xA0}), 3);

        assertEquals(0b101, reader.readBits(3));
        reader.finish();
    }

    @Test
    void rejectsNonZeroPadding() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xA1}), 3);

        assertEquals(0b101, reader.readBits(3));
        assertThrows(IOException.class, reader::finish);
    }

    @Test
    void rejectsTruncatedPayload() {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAA}), 16);

        assertThrows(IOException.class, () -> reader.readBits(16));
    }

    @Test
    void rejectsReadingBeyondDeclaredBitLength() {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAA}), 7);

        assertThrows(IllegalStateException.class, () -> reader.readBits(8));
    }

    @Test
    void rejectsTrailingBytes() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAA, 0x00}), 8);

        assertEquals(0xAA, reader.readBits(8));
        assertThrows(IOException.class, reader::finish);
    }

    @Test
    void rejectsFinishBeforeAllMeaningfulBitsAreRead() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{(byte) 0xAA}), 8);

        reader.readBit();
        assertThrows(IOException.class, reader::finish);
    }

    @Test
    void readsThirtyTwoBits() throws IOException {
        BitReader reader = new BitReader(
                new ByteArrayInputStream(new byte[]{
                        (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF
                }), 32);

        assertEquals(0x89ABCDEF, reader.readBits(32));
        reader.finish();
    }

    @Test
    void rejectsNegativeBitLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new BitReader(new ByteArrayInputStream(new byte[0]), -1));
    }

    @Test
    void rejectsInvalidReadCount() {
        BitReader reader = new BitReader(new ByteArrayInputStream(new byte[0]), 0);

        assertThrows(IllegalArgumentException.class, () -> reader.readBits(-1));
        assertThrows(IllegalArgumentException.class, () -> reader.readBits(33));
    }
}
