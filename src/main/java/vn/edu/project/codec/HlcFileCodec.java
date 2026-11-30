package vn.edu.project.codec;

import vn.edu.project.algorithm.HuffmanDecoder;
import vn.edu.project.algorithm.HuffmanEncodedData;
import vn.edu.project.algorithm.HuffmanEncoder;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;

/** Reads and writes the version 1 HLC container for Huffman data. */
public final class HlcFileCodec {
    public static final int HEADER_SIZE = 32;
    public static final int VERSION = 1;
    public static final int ALGORITHM_HUFFMAN = 1;
    public static final int ALGORITHM_LZW = 2;
    private static final byte[] MAGIC = "HLC1".getBytes(StandardCharsets.US_ASCII);

    private final HuffmanEncoder encoder = new HuffmanEncoder();
    private final HuffmanDecoder decoder = new HuffmanDecoder();

    public byte[] encodeHuffman(byte[] original) throws IOException {
        if (original == null) {
            throw new NullPointerException("original");
        }
        HuffmanEncodedData encoded = encoder.encode(original);
        byte[] metadata = encoded.getMetadata();
        byte[] payload = encoded.getPayload();

        long expectedPayloadBytes = bytesForBits(encoded.getPayloadBitLength());
        if (metadata.length < 0 || expectedPayloadBytes != payload.length) {
            throw new IOException("Encoded Huffman lengths are inconsistent");
        }

        long totalLength;
        try {
            totalLength = Math.addExact(HEADER_SIZE,
                    Math.addExact((long) metadata.length, expectedPayloadBytes));
        } catch (ArithmeticException ex) {
            throw new IOException("HLC file size overflow", ex);
        }
        if (totalLength > Integer.MAX_VALUE) {
            throw new IOException("HLC output exceeds Java byte[] capacity");
        }

        CRC32 crc = new CRC32();
        crc.update(original);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream((int) totalLength);
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.write(MAGIC);
            out.writeByte(VERSION);
            out.writeByte(ALGORITHM_HUFFMAN);
            out.writeShort(0); // Flags
            out.writeLong(original.length);
            out.writeInt(metadata.length);
            out.writeLong(encoded.getPayloadBitLength());
            out.writeInt((int) crc.getValue());
            out.write(metadata);
            out.write(payload);
        }
        return bytes.toByteArray();
    }

    public byte[] decode(byte[] file) throws IOException {
        if (file == null) {
            throw new NullPointerException("file");
        }
        if (file.length < HEADER_SIZE) {
            throw new IOException("Truncated HLC header");
        }

        ByteBuffer header = ByteBuffer.wrap(file, 0, HEADER_SIZE)
                .order(ByteOrder.BIG_ENDIAN);
        byte[] magic = new byte[4];
        header.get(magic);
        if (!Arrays.equals(magic, MAGIC)) {
            throw new IOException("Invalid HLC magic");
        }

        int version = Byte.toUnsignedInt(header.get());
        int algorithm = Byte.toUnsignedInt(header.get());
        int flags = Short.toUnsignedInt(header.getShort());
        long originalSize = header.getLong();
        int metadataLength = header.getInt();
        long payloadBitLength = header.getLong();
        long expectedCrc = Integer.toUnsignedLong(header.getInt());

        if (version != VERSION) {
            throw new IOException("Unsupported HLC version: " + version);
        }
        if (algorithm != ALGORITHM_HUFFMAN) {
            if (algorithm == ALGORITHM_LZW) {
                throw new IOException("LZW decoding is not implemented yet");
            }
            throw new IOException("Unsupported HLC algorithm: " + algorithm);
        }
        if (flags != 0) {
            throw new IOException("Unsupported HLC flags");
        }
        if (originalSize < 0 || metadataLength < 0 || payloadBitLength < 0) {
            throw new IOException("HLC size fields exceed supported Java limits");
        }
        if (originalSize > Integer.MAX_VALUE) {
            throw new IOException("Original data exceeds Java byte[] capacity");
        }

        long payloadLength = bytesForBits(payloadBitLength);
        long expectedLength;
        try {
            expectedLength = Math.addExact(HEADER_SIZE,
                    Math.addExact((long) metadataLength, payloadLength));
        } catch (ArithmeticException ex) {
            throw new IOException("HLC declared file size overflow", ex);
        }
        if (expectedLength != file.length) {
            throw new IOException("HLC file length mismatch: expected "
                    + expectedLength + " bytes, found " + file.length);
        }

        int metadataStart = HEADER_SIZE;
        int payloadStart = metadataStart + metadataLength;
        byte[] metadata = Arrays.copyOfRange(file, metadataStart, payloadStart);
        byte[] payload = Arrays.copyOfRange(file, payloadStart, file.length);

        byte[] original = decoder.decode(metadata, payload, payloadBitLength, originalSize);
        CRC32 crc = new CRC32();
        crc.update(original);
        if (crc.getValue() != expectedCrc) {
            throw new IOException("HLC CRC32 mismatch");
        }
        return original;
    }

    private static long bytesForBits(long bitLength) {
        return bitLength / 8 + (bitLength % 8 == 0 ? 0 : 1);
    }
}
