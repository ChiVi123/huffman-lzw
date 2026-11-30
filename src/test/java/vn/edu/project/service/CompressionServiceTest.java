package vn.edu.project.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CompressionServiceTest {
    @TempDir
    Path tempDir;

    private final CompressionService service = new CompressionService();

    @Test
    void roundTripsRepresentativeInputsWithBothAlgorithms() throws IOException {
        byte[][] inputs = {
                new byte[0],
                "BANANA_BANDANA".getBytes(java.nio.charset.StandardCharsets.UTF_8),
                repeatedBytes(20_000, (byte) 'A'),
                allByteValues(),
                randomBytes(64_000)
        };

        for (String algorithm : new String[]{"HUFFMAN", "LZW"}) {
            for (int i = 0; i < inputs.length; i++) {
                Path source = tempDir.resolve(algorithm + "-input-" + i + ".bin");
                Path compressed = tempDir.resolve(algorithm + "-packed-" + i + ".hlc");
                Path restored = tempDir.resolve(algorithm + "-restored-" + i + ".bin");

                Files.write(source, inputs[i]);
                service.compress(source, compressed, algorithm);
                service.decompress(compressed, restored);

                byte[] actual = Files.readAllBytes(restored);
                assertArrayEquals(inputs[i], actual,
                        algorithm + " must restore input " + i);
                assertArrayEquals(sha256(inputs[i]), sha256(actual),
                        algorithm + " SHA-256 mismatch for input " + i);
            }
        }
    }

    @Test
    void acceptsTrimmedCaseInsensitiveAlgorithmName() throws IOException {
        Path source = tempDir.resolve("source.bin");
        Path compressed = tempDir.resolve("packed.hlc");
        Path restored = tempDir.resolve("restored.bin");
        byte[] input = "integration test".getBytes(
                java.nio.charset.StandardCharsets.UTF_8);

        Files.write(source, input);
        service.compress(source, compressed, "  lZw  ");
        service.decompress(compressed, restored);

        assertArrayEquals(input, Files.readAllBytes(restored));
    }

    @Test
    void rejectsUnsupportedAlgorithmWithoutOverwritingOutput() throws IOException {
        Path source = tempDir.resolve("source.bin");
        Path output = tempDir.resolve("existing.hlc");
        byte[] existing = {9, 8, 7};
        Files.write(source, new byte[]{1, 2, 3});
        Files.write(output, existing);

        assertThrows(IOException.class,
                () -> service.compress(source, output, "UNKNOWN"));
        assertArrayEquals(existing, Files.readAllBytes(output));
    }

    @Test
    void invalidContainerDoesNotOverwriteExistingRestoredFile() throws IOException {
        Path invalidContainer = tempDir.resolve("invalid.hlc");
        Path output = tempDir.resolve("restored.bin");
        byte[] existing = {4, 5, 6};
        Files.write(invalidContainer, new byte[]{'B', 'A', 'D'});
        Files.write(output, existing);

        assertThrows(IOException.class,
                () -> service.decompress(invalidContainer, output));
        assertArrayEquals(existing, Files.readAllBytes(output));
    }

    private static byte[] repeatedBytes(int size, byte value) {
        byte[] data = new byte[size];
        Arrays.fill(data, value);
        return data;
    }

    private static byte[] allByteValues() {
        byte[] data = new byte[256];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        return data;
    }

    private static byte[] randomBytes(int size) {
        byte[] data = new byte[size];
        new Random(20261130L).nextBytes(data);
        return data;
    }

    private static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException ex) {
            throw new AssertionError("SHA-256 must be available in the Java runtime", ex);
        }
    }
}
