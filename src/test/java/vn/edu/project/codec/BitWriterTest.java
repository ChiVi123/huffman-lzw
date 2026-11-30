package vn.edu.project.codec;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BitWriterTest {
    @Test
    void emptyPayloadProducesNoBytes() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.finish();

        assertArrayEquals(new byte[0], output.toByteArray());
        assertEquals(0, writer.getBitCount());
    }

    @Test
    void writesSingleOneBitAndZeroPads() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBit(1);
        writer.finish();

        assertArrayEquals(new byte[]{(byte) 0x80}, output.toByteArray());
        assertEquals(1, writer.getBitCount());
    }

    @Test
    void writesByteInMsbFirstOrder() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBits(0xAA, 8);
        writer.finish();

        assertArrayEquals(new byte[]{(byte) 0xAA}, output.toByteArray());
    }

    @Test
    void writesTwelveBitsAcrossByteBoundary() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBits(0xABC, 12);
        writer.finish();

        assertArrayEquals(new byte[]{(byte) 0xAB, (byte) 0xC0}, output.toByteArray());
        assertEquals(12, writer.getBitCount());
    }

    @Test
    void writesConsecutiveTwelveBitCodesWithoutAlignment() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBits(0x001, 12);
        writer.writeBits(0x002, 12);
        writer.finish();

        assertArrayEquals(new byte[]{0x00, 0x10, 0x00, 0x20}, output.toByteArray());
        assertEquals(24, writer.getBitCount());
    }

    @Test
    void padsRemainingBitsWithZero() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBits(0b101, 3);
        writer.finish();

        assertArrayEquals(new byte[]{(byte) 0xA0}, output.toByteArray());
    }

    @Test
    void writesAllThirtyTwoBits() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(output);

        writer.writeBits(0x89ABCDEF, 32);
        writer.finish();

        assertArrayEquals(new byte[]{
                (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF
        }, output.toByteArray());
    }

    @Test
    void rejectsInvalidBitCount() {
        BitWriter writer = new BitWriter(new ByteArrayOutputStream());

        assertThrows(IllegalArgumentException.class, () -> writer.writeBits(0, -1));
        assertThrows(IllegalArgumentException.class, () -> writer.writeBits(0, 33));
    }

    @Test
    void rejectsInvalidSingleBit() {
        BitWriter writer = new BitWriter(new ByteArrayOutputStream());

        assertThrows(IllegalArgumentException.class, () -> writer.writeBit(2));
    }

    @Test
    void rejectsWritesAfterFinish() throws IOException {
        BitWriter writer = new BitWriter(new ByteArrayOutputStream());
        writer.finish();

        assertThrows(IllegalStateException.class, () -> writer.writeBit(0));
    }
}
