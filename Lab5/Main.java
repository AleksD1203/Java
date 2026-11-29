import io.FileStorage;
import io.OperationReport;
import task1.MaxWordsFinder;
import task3.CipherService;
import task4.TagFrequencyAnalyzer;

import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final FileStorage fileStorage = new FileStorage();
    private static final MaxWordsFinder maxWordsFinder = new MaxWordsFinder();
    private static final CipherService cipherService = new CipherService();
    private static final TagFrequencyAnalyzer tagAnalyzer = new TagFrequencyAnalyzer();

    private static OperationReport lastReport;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1 -> handleMaxWords();
                case 2 -> handleEncrypt();
                case 3 -> handleDecrypt();
                case 4 -> handleAnalyzeTags();
                case 5 -> handleSaveReport();
                case 6 -> handleLoadReport();
                case 0 -> running = false;
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Lab 5: I/O Streams ===");
        System.out.println("1. Find line with max words in file");
        System.out.println("2. Encrypt file (FilterWriter)");
        System.out.println("3. Decrypt file (FilterReader)");
        System.out.println("4. Count HTML tag frequency by URL");
        System.out.println("5. Save last result to file (serialization)");
        System.out.println("6. Load saved result from file");
        System.out.println("0. Exit");
    }

    private static void handleMaxWords() {
        String path = readPath("Enter input file path: ");
        try {
            MaxWordsFinder.Result result = maxWordsFinder.findMaxWordsLine(path);
            if (result == null) {
                System.out.println("File is empty or has no words.");
                return;
            }
            System.out.println("Line #" + result.getLineNumber() + " (" + result.getWordCount() + " words):");
            System.out.println(result.getText());
            lastReport = new OperationReport(
                    "MaxWordsFinder",
                    path,
                    "Line #" + result.getLineNumber() + " (" + result.getWordCount() + " words): " + result.getText()
            );
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    private static void handleEncrypt() {
        String inputPath = readPath("Enter source file path: ");
        String outputPath = readPath("Enter output file path: ");
        char key = readKeyChar("Enter key character: ");
        try {
            cipherService.encryptFile(inputPath, outputPath, key);
            String preview = fileStorage.readText(outputPath);
            System.out.println("Encrypted file saved to: " + outputPath);
            System.out.println("Encrypted content:\n" + preview);
            lastReport = new OperationReport(
                    "Encrypt",
                    inputPath + " -> " + outputPath,
                    "Key: '" + key + "' (code " + (int) key + ")"
            );
        } catch (IOException e) {
            System.out.println("Encryption error: " + e.getMessage());
        }
    }

    private static void handleDecrypt() {
        String inputPath = readPath("Enter encrypted file path: ");
        String outputPath = readPath("Enter decrypted output file path: ");
        char key = readKeyChar("Enter key character: ");
        try {
            cipherService.decryptFile(inputPath, outputPath, key);
            String preview = fileStorage.readText(outputPath);
            System.out.println("Decrypted file saved to: " + outputPath);
            System.out.println("Decrypted content:\n" + preview);
            lastReport = new OperationReport(
                    "Decrypt",
                    inputPath + " -> " + outputPath,
                    "Key: '" + key + "' (code " + (int) key + ")"
            );
        } catch (IOException e) {
            System.out.println("Decryption error: " + e.getMessage());
        }
    }

private static void handleAnalyzeTags() {
        String url = readNonEmpty("Enter URL (e.g. https://example.com): ");
        try {
            Map<String, Integer> rawCounts = tagAnalyzer.analyzeUrl(url);
            if (rawCounts.isEmpty()) {
                System.out.println("No HTML tags found.");
                return;
            }

            Map<String, Integer> byName = tagAnalyzer.sortByTagName(rawCounts);
            Map<String, Integer> byFreq = tagAnalyzer.sortByFrequency(rawCounts);

            StringBuilder summary = new StringBuilder();

            System.out.println("\n--- Tags (lexicographical order) ---");
            for (Map.Entry<String, Integer> entry : byName.entrySet()) {
                String line = entry.getKey() + ": " + entry.getValue();
                System.out.println(line);
                summary.append(line).append("\n");
            }

            System.out.println("\n--- Tags (by frequency ascending) ---");
            for (Map.Entry<String, Integer> entry : byFreq.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }

            lastReport = new OperationReport(
                    "TagFrequencyAnalyzer",
                    url,
                    "Unique tags: " + rawCounts.size() + "\n" + summary.toString().trim()
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid URL: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Network error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Request interrupted.");
        }
    }

    private static void handleSaveReport() {
        if (lastReport == null) {
            System.out.println("No operation result to save yet.");
            return;
        }
        String path = readPath("Enter file path to save object (e.g. report.dat): ");
        try {
            fileStorage.saveReport(path, lastReport);
            System.out.println("Report saved to: " + path);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    private static void handleLoadReport() {
        String path = readPath("Enter file path to load object: ");
        try {
            OperationReport loaded = fileStorage.loadReport(path);
            System.out.println("\n--- Loaded Report ---");
            System.out.println(loaded);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer, try again.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private static String readPath(String prompt) {
        String path = readNonEmpty(prompt);
        if (path.length() >= 2 && path.startsWith("\"") && path.endsWith("\"")) {
            return path.substring(1, path.length() - 1);
        }
        return path;
    }

    private static char readKeyChar(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input.length() == 1) {
                return input.charAt(0);
            }
            System.out.println("Enter exactly one character.");
        }
    }
}