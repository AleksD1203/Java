import io.FileStorage;
import io.OperationReport;
import task1.MaxWordsFinder;
import task3.CipherService;
import task4.TagFrequencyAnalyzer;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final String BUNDLE_BASE = "location.messages";
    private static final String LOG_FILE = "lab10.log";

    private static final FileStorage fileStorage = new FileStorage();
    private static final MaxWordsFinder maxWordsFinder = new MaxWordsFinder();
    private static final CipherService cipherService = new CipherService();
    private static final TagFrequencyAnalyzer tagAnalyzer = new TagFrequencyAnalyzer();

    private static Scanner scanner;
    private static FileHandler fileHandler;
    private static ResourceBundle bundle;
    private static OperationReport lastReport;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        setupLogging();
        setLanguage(Locale.of("en"));
        scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        LOGGER.finest("Internal startup trace (filtered out by logger level FINE)");
        LOGGER.fine("ResourceBundle loaded for initial locale: en");
        LOGGER.info("Application started");

        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt(msg("prompt.option"));
                LOGGER.fine("Menu option selected: " + choice);
                switch (choice) {
                    case 1 -> handleMaxWords();
                    case 2 -> handleEncrypt();
                    case 3 -> handleDecrypt();
                    case 4 -> handleAnalyzeTags();
                    case 5 -> handleSaveReport();
                    case 6 -> handleLoadReport();
                    case 7 -> handleChangeLanguage();
                    case 0 -> {
                        LOGGER.info("User requested exit");
                        running = false;
                    }
                    default -> {
                        LOGGER.warning("Unknown menu option entered: " + choice);
                        System.out.println(msg("error.unknown_option"));
                    }
                }
            }
        } finally {
            LOGGER.info("Application terminated");
            if (scanner != null) {
                scanner.close();
            }
            if (fileHandler != null) {
                fileHandler.close();
            }
        }
    }

    private static void setupLogging() {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.FINE);

        Formatter formatter = new Formatter() {
            @Override
            public String format(LogRecord record) {
                return String.format("[%1$tF %1$tT] [%2$-7s] %3$s%n",
                        record.getMillis(),
                        record.getLevel().getName(),
                        formatMessage(record));
            }
        };

        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.INFO);
        consoleHandler.setFormatter(formatter);
        try {
            consoleHandler.setEncoding(StandardCharsets.UTF_8.name());
        } catch (IOException ignored) {
        }
        LOGGER.addHandler(consoleHandler);

        try {
            fileHandler = new FileHandler(LOG_FILE, false);
            fileHandler.setLevel(Level.FINE);
            fileHandler.setFormatter(formatter);
            fileHandler.setEncoding(StandardCharsets.UTF_8.name());
            LOGGER.addHandler(fileHandler);
        } catch (IOException e) {
            LOGGER.severe("Failed to initialize log file " + LOG_FILE + ": " + e.getMessage());
        }
    }

    private static void setLanguage(Locale locale) {
        bundle = ResourceBundle.getBundle(BUNDLE_BASE, locale);
        LOGGER.finest("Bundle cache updated for locale: " + locale.getLanguage());
    }

    private static String msg(String key) {
        return bundle.getString(key);
    }

    private static String msg(String key, Object... args) {
        return MessageFormat.format(bundle.getString(key), args);
    }

    private static void printMenu() {
        System.out.println("\n" + msg("menu.title"));
        System.out.println(msg("menu.1"));
        System.out.println(msg("menu.2"));
        System.out.println(msg("menu.3"));
        System.out.println(msg("menu.4"));
        System.out.println(msg("menu.5"));
        System.out.println(msg("menu.6"));
        System.out.println(msg("menu.7"));
        System.out.println(msg("menu.0"));
    }

    private static void handleChangeLanguage() {
        System.out.println("\n" + msg("lang.menu_title"));
        int choice = readInt(msg("lang.prompt"));
        Locale locale;
        String label;
        switch (choice) {
            case 1 -> {
                locale = Locale.of("en");
                label = "English";
            }
            case 2 -> {
                locale = Locale.of("uk");
                label = "Українська";
            }
            case 3 -> {
                locale = Locale.of("de");
                label = "Deutsch";
            }
            default -> {
                LOGGER.warning("Invalid language choice: " + choice);
                System.out.println(msg("error.unknown_option"));
                return;
            }
        }
        setLanguage(locale);
        LOGGER.info("Interface language switched to: " + label);
        System.out.println(msg("lang.changed", label));
    }

    private static void handleMaxWords() {
        String path = readPath(msg("prompt.input_file"));
        LOGGER.fine("Running MaxWordsFinder on file: " + path);
        try {
            MaxWordsFinder.Result result = maxWordsFinder.findMaxWordsLine(path);
            if (result == null) {
                LOGGER.warning("File has no words: " + path);
                System.out.println(msg("msg.empty_file"));
                return;
            }
            System.out.println(msg("msg.max_words_result", result.getLineNumber(), result.getWordCount()));
            System.out.println(result.getText());
            lastReport = new OperationReport(
                    "MaxWordsFinder",
                    path,
                    "Line #" + result.getLineNumber() + " (" + result.getWordCount() + " words): " + result.getText()
            );
            LOGGER.info("MaxWordsFinder completed for " + path + " (words=" + result.getWordCount() + ")");
        } catch (IOException e) {
            LOGGER.severe("File error in MaxWordsFinder (" + path + "): " + e.getMessage());
            System.out.println(msg("error.file", e.getMessage()));
        }
    }

    private static void handleEncrypt() {
        String inputPath = readPath(msg("prompt.source_file"));
        String outputPath = readPath(msg("prompt.output_file"));
        char key = readKeyChar(msg("prompt.key_char"));
        LOGGER.fine("Encrypting " + inputPath + " -> " + outputPath + " with key code " + (int) key);
        try {
            cipherService.encryptFile(inputPath, outputPath, key);
            String preview = fileStorage.readText(outputPath);
            System.out.println(msg("msg.encrypted_saved", outputPath));
            System.out.println(msg("msg.encrypted_content") + "\n" + preview);
            lastReport = new OperationReport(
                    "Encrypt",
                    inputPath + " -> " + outputPath,
                    "Key: '" + key + "' (code " + (int) key + ")"
            );
            LOGGER.info("File encrypted successfully: " + outputPath);
        } catch (IOException e) {
            LOGGER.severe("Encryption error (" + inputPath + "): " + e.getMessage());
            System.out.println(msg("error.encrypt", e.getMessage()));
        }
    }

    private static void handleDecrypt() {
        String inputPath = readPath(msg("prompt.encrypted_file"));
        String outputPath = readPath(msg("prompt.decrypted_file"));
        char key = readKeyChar(msg("prompt.key_char"));
        LOGGER.fine("Decrypting " + inputPath + " -> " + outputPath + " with key code " + (int) key);
        try {
            cipherService.decryptFile(inputPath, outputPath, key);
            String preview = fileStorage.readText(outputPath);
            System.out.println(msg("msg.decrypted_saved", outputPath));
            System.out.println(msg("msg.decrypted_content") + "\n" + preview);
            lastReport = new OperationReport(
                    "Decrypt",
                    inputPath + " -> " + outputPath,
                    "Key: '" + key + "' (code " + (int) key + ")"
            );
            LOGGER.info("File decrypted successfully: " + outputPath);
        } catch (IOException e) {
            LOGGER.severe("Decryption error (" + inputPath + "): " + e.getMessage());
            System.out.println(msg("error.decrypt", e.getMessage()));
        }
    }

    private static void handleAnalyzeTags() {
        String url = readNonEmpty(msg("prompt.url"));
        LOGGER.fine("Requesting URL for tag analysis: " + url);
        try {
            Map<String, Integer> rawCounts = tagAnalyzer.analyzeUrl(url);
            if (rawCounts.isEmpty()) {
                LOGGER.warning("No HTML tags found at URL: " + url);
                System.out.println(msg("msg.no_tags"));
                return;
            }

            Map<String, Integer> byName = tagAnalyzer.sortByTagName(rawCounts);
            Map<String, Integer> byFreq = tagAnalyzer.sortByFrequency(rawCounts);

            StringBuilder summary = new StringBuilder();

            System.out.println("\n" + msg("msg.tags_alpha"));
            for (Map.Entry<String, Integer> entry : byName.entrySet()) {
                String line = entry.getKey() + ": " + entry.getValue();
                System.out.println(line);
                summary.append(line).append("\n");
            }

            System.out.println("\n" + msg("msg.tags_freq"));
            for (Map.Entry<String, Integer> entry : byFreq.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }

            lastReport = new OperationReport(
                    "TagFrequencyAnalyzer",
                    url,
                    "Unique tags: " + rawCounts.size() + "\n" + summary.toString().trim()
            );
            LOGGER.info("Tag analysis completed for " + url + " (unique tags=" + rawCounts.size() + ")");
        } catch (IllegalArgumentException e) {
            LOGGER.warning("Invalid URL provided (" + url + "): " + e.getMessage());
            System.out.println(msg("error.invalid_url", e.getMessage()));
        } catch (IOException e) {
            LOGGER.severe("Network error (" + url + "): " + e.getMessage());
            System.out.println(msg("error.network", e.getMessage()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.severe("Request interrupted for " + url);
            System.out.println(msg("error.interrupted"));
        }
    }

    private static void handleSaveReport() {
        if (lastReport == null) {
            LOGGER.warning("Attempted to save report when none exists");
            System.out.println(msg("msg.no_report"));
            return;
        }
        String path = readPath(msg("prompt.save_report"));
        LOGGER.fine("Serializing report to: " + path);
        try {
            fileStorage.saveReport(path, lastReport);
            System.out.println(msg("msg.report_saved", path));
            LOGGER.info("Report serialized to: " + path);
        } catch (IOException e) {
            LOGGER.severe("Failed to save report (" + path + "): " + e.getMessage());
            System.out.println(msg("error.save", e.getMessage()));
        }
    }

    private static void handleLoadReport() {
        String path = readPath(msg("prompt.load_report"));
        LOGGER.fine("Deserializing report from: " + path);
        try {
            OperationReport loaded = fileStorage.loadReport(path);
            System.out.println("\n" + msg("msg.loaded_report"));
            System.out.println(loaded);
            LOGGER.info("Report deserialized from: " + path);
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.severe("Failed to load report (" + path + "): " + e.getMessage());
            System.out.println(msg("error.load", e.getMessage()));
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            LOGGER.finest("Raw integer input: '" + input + "'");
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                LOGGER.warning("Invalid integer input: '" + input + "'");
                System.out.println(msg("error.invalid_int"));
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
            LOGGER.warning("Empty input rejected");
            System.out.println(msg("error.empty_input"));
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
            LOGGER.warning("Invalid key length: " + input.length());
            System.out.println(msg("error.single_char"));
        }
    }
}