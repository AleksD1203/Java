import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final PrimeBinaryAnalyzer analyzer = new PrimeBinaryAnalyzer();

    public static void main(String[] args) {
        System.out.println("=== Lab 7: Lambdas & Stream API (Variant 7) ===");
        System.out.println("Find prime <= n with maximum zeros in binary representation.");

        while (true) {
            int n = readInt("\nEnter natural number n >= 2 (or 0 to exit): ");
            if (n == 0) {
                break;
            }
            if (n < 2) {
                System.out.println("Error: smallest prime number is 2. Enter n >= 2.");
                continue;
            }

            long startTime = System.nanoTime();
            PrimeBinaryAnalyzer.AnalysisResult result = analyzer.analyze(n);
            long elapsedMicros = (System.nanoTime() - startTime) / 1000;

            System.out.println("Upper bound (n): " + result.limit());
            System.out.println("Max binary zeros: " + result.maxZeros());
            System.out.println("First matching prime: " + result.firstPrime()
                    + " -> " + Integer.toBinaryString(result.firstPrime()) + "(2)");

            if (result.allBestPrimes().size() > 1) {
                System.out.println("Largest matching prime: " + result.lastPrime()
                        + " -> " + Integer.toBinaryString(result.lastPrime()) + "(2)");
                System.out.println("All matching primes (" + result.allBestPrimes().size() + "): "
                        + analyzer.formatPrimes(result.allBestPrimes()));
            }
            System.out.println("Execution time: " + elapsedMicros + " us");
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
}