package vn.edu.project.algorithm;

/**
 * Hợp đồng thuật toán ở mức byte.
 * Metadata/định dạng tệp sẽ được quản lý ở tầng codec.
 */
public interface CompressionAlgorithm {
    byte[] compress(byte[] input);
    byte[] decompress(byte[] encoded);
    String name();
}
