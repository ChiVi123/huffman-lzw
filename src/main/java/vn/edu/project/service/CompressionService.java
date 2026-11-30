package vn.edu.project.service;

import vn.edu.project.codec.HlcFileCodec;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/** Coordinates file I/O and the HLC container. */
public class CompressionService {
    private final HlcFileCodec codec = new HlcFileCodec();

    public void compress(Path input, Path output, String algorithm) throws IOException {
        if (input == null || output == null || algorithm == null) {
            throw new NullPointerException("input, output and algorithm must not be null");
        }
        String normalized = algorithm.trim().toUpperCase(Locale.ROOT);
        byte[] original = Files.readAllBytes(input);
        byte[] compressed;
        if ("HUFFMAN".equals(normalized)) {
            compressed = codec.encodeHuffman(original);
        } else if ("LZW".equals(normalized)) {
            compressed = codec.encodeLzw(original);
        } else {
            throw new IOException("Unsupported compression algorithm: " + algorithm);
        }
        writeAfterSuccess(output, compressed);
    }

    public void decompress(Path input, Path output) throws IOException {
        if (input == null || output == null) {
            throw new NullPointerException("input and output must not be null");
        }
        byte[] container = Files.readAllBytes(input);
        byte[] original = codec.decode(container);
        writeAfterSuccess(output, original);
    }

    private void writeAfterSuccess(Path output, byte[] content) throws IOException {
        Path absolute = output.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent == null) {
            throw new IOException("Output path has no parent directory");
        }
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, ".hlc-", ".tmp");
        boolean moved = false;
        try {
            Files.write(temporary, content);
            try {
                Files.move(temporary, absolute,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } finally {
            if (!moved) {
                Files.deleteIfExists(temporary);
            }
        }
    }
}
