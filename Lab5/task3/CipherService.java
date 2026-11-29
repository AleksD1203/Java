package task3;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class CipherService {

    public void encryptFile(String inputPath, String outputPath, char key) throws IOException {
        Path outPath = Path.of(outputPath);
        ensureParentDir(outPath);

        try (BufferedReader reader = Files.newBufferedReader(Path.of(inputPath), StandardCharsets.UTF_8);
             EncryptingWriter writer = new EncryptingWriter(
                     Files.newBufferedWriter(outPath, StandardCharsets.UTF_8), key)) {
            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                writer.write(buffer, 0, read);
            }
        }
    }

    public void decryptFile(String inputPath, String outputPath, char key) throws IOException {
        Path outPath = Path.of(outputPath);
        ensureParentDir(outPath);

        try (DecryptingReader reader = new DecryptingReader(
                     Files.newBufferedReader(Path.of(inputPath), StandardCharsets.UTF_8), key);
             BufferedWriter writer = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8)) {
            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                writer.write(buffer, 0, read);
            }
        }
    }

    private void ensureParentDir(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }
}