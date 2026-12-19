import java.nio.file.Files;
import java.nio.file.Path;

public class CreateBinaryTestFile {
    public static void main(String[] args) throws Exception {
        byte[] data = new byte[256 * 4];

        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }

        Path output = Path.of("data/gui-test/all-bytes.bin");
        Files.write(output, data);

        System.out.println("Created: " + output);
        System.out.println("Size: " + Files.size(output) + " bytes");
    }
}
