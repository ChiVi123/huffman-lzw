package vn.edu.project.benchmark;

import vn.edu.project.codec.HlcFileCodec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * Reproducible in-memory benchmark for Huffman and LZW using complete HLC files.
 *
 * Usage: BenchmarkRunner <input-directory> <output.csv> [warmup-rounds] [measure-rounds]
 */
public final class BenchmarkRunner {
    private static final String[] ALGORITHMS = {"HUFFMAN", "LZW"};
    private final HlcFileCodec codec = new HlcFileCodec();

    private BenchmarkRunner() {}

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 4) {
            System.err.println("Usage: BenchmarkRunner <input-directory> <output.csv> "
                    + "[warmup-rounds] [measure-rounds]");
            System.exit(2);
        }

        Path inputDirectory = Path.of(args[0]).toAbsolutePath().normalize();
        Path outputCsv = Path.of(args[1]).toAbsolutePath().normalize();
        int warmupRounds = args.length >= 3 ? parsePositiveOrZero(args[2], "warmup-rounds") : 2;
        int measureRounds = args.length >= 4 ? parsePositive(args[3], "measure-rounds") : 5;

        if (!Files.isDirectory(inputDirectory)) {
            throw new IOException("Input path is not a directory: " + inputDirectory);
        }
        if (outputCsv.startsWith(inputDirectory)) {
            throw new IOException("CSV output must be outside the input directory");
        }

        List<Path> inputs;
        try (var paths = Files.walk(inputDirectory)) {
            inputs = paths.filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(Path::toString))
                    .toList();
        }
        if (inputs.isEmpty()) {
            throw new IOException("No regular input files found in: " + inputDirectory);
        }

        BenchmarkRunner runner = new BenchmarkRunner();
        List<String> rows = new ArrayList<>();
        rows.add("file,original_bytes,algorithm,hlc_bytes,compression_ratio,"
                + "space_saving_percent,avg_compress_ms,median_compress_ms,"
                + "avg_decompress_ms,median_decompress_ms,sha256,verified");

        for (Path input : inputs) {
            byte[] original = Files.readAllBytes(input);
            String relativeName = inputDirectory.relativize(input).toString();
            for (String algorithm : ALGORITHMS) {
                rows.add(runner.measure(relativeName, original, algorithm,
                        warmupRounds, measureRounds));
            }
        }

        Path parent = outputCsv.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputCsv, rows, StandardCharsets.UTF_8);
        System.out.printf(Locale.ROOT, "Benchmark complete: %d files, %d algorithms, %d rows%n",
                inputs.size(), ALGORITHMS.length, rows.size() - 1);
        System.out.println("CSV: " + outputCsv);
    }

    private String measure(String fileName, byte[] original, String algorithm,
                           int warmupRounds, int measureRounds) throws IOException {
        for (int i = 0; i < warmupRounds; i++) {
            byte[] packed = encode(original, algorithm);
            byte[] restored = codec.decode(packed);
            verify(original, restored, algorithm, fileName);
        }

        long[] compressNanos = new long[measureRounds];
        long[] decompressNanos = new long[measureRounds];
        byte[] lastContainer = null;
        for (int i = 0; i < measureRounds; i++) {
            long start = System.nanoTime();
            byte[] container = encode(original, algorithm);
            compressNanos[i] = System.nanoTime() - start;

            start = System.nanoTime();
            byte[] restored = codec.decode(container);
            decompressNanos[i] = System.nanoTime() - start;
            verify(original, restored, algorithm, fileName);
            lastContainer = container;
        }

        long compressedBytes = lastContainer.length;
        double ratio = original.length == 0
                ? (compressedBytes == 0 ? 0.0 : Double.POSITIVE_INFINITY)
                : (double) compressedBytes / original.length;
        double savingPercent = original.length == 0
                ? 0.0 : (1.0 - ratio) * 100.0;

        return csv(fileName) + "," + original.length + "," + algorithm + ","
                + compressedBytes + "," + format(ratio) + "," + format(savingPercent) + ","
                + format(toMillis(mean(compressNanos))) + ","
                + format(toMillis(median(compressNanos))) + ","
                + format(toMillis(mean(decompressNanos))) + ","
                + format(toMillis(median(decompressNanos))) + ","
                + sha256(original) + ",true";
    }

    private byte[] encode(byte[] input, String algorithm) throws IOException {
        return "HUFFMAN".equals(algorithm)
                ? codec.encodeHuffman(input) : codec.encodeLzw(input);
    }

    private static void verify(byte[] original, byte[] restored,
                               String algorithm, String fileName) throws IOException {
        if (!Arrays.equals(original, restored)) {
            throw new IOException("Round-trip verification failed: "
                    + algorithm + " / " + fileName);
        }
    }

    private static int parsePositive(String value, String name) {
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            throw new IllegalArgumentException(name + " must be at least 1");
        }
        return parsed;
    }

    private static int parsePositiveOrZero(String value, String name) {
        int parsed = Integer.parseInt(value);
        if (parsed < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        return parsed;
    }

    private static long mean(long[] values) {
        long sum = 0;
        for (long value : values) {
            sum += value;
        }
        return sum / values.length;
    }

    private static long median(long[] values) {
        long[] sorted = values.clone();
        Arrays.sort(sorted);
        int middle = sorted.length / 2;
        return sorted.length % 2 == 0
                ? (sorted[middle - 1] + sorted[middle]) / 2
                : sorted[middle];
    }

    private static double toMillis(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static String sha256(byte[] data) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException ex) {
            throw new AssertionError("SHA-256 must be available in the Java runtime", ex);
        }
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.6f", value);
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
