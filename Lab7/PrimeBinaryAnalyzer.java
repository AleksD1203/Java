import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class PrimeBinaryAnalyzer {

    public record AnalysisResult(
            int limit,
            int maxZeros,
            int firstPrime,
            int lastPrime,
            List<Integer> allBestPrimes
    ) {
    }

    private static final IntPredicate IS_PRIME = number -> {
        if (number < 2) {
            return false;
        }
        if (number == 2) {
            return true;
        }
        if (number % 2 == 0) {
            return false;
        }
        return IntStream.iterate(3, d -> d <= number / d, d -> d + 2)
                .noneMatch(divisor -> number % divisor == 0);
    };

    private static final IntUnaryOperator COUNT_BINARY_ZEROS = number ->
            (int) Integer.toBinaryString(number)
                    .chars()
                    .filter(ch -> ch == '0')
                    .count();

    public AnalysisResult analyze(int limit) {
        if (limit < 2) {
            throw new IllegalArgumentException("Upper bound must be at least 2.");
        }

        List<Integer> primes = IntStream.rangeClosed(2, limit)
                .filter(IS_PRIME)
                .boxed()
                .toList();

        int maxZeros = primes.stream()
                .mapToInt(COUNT_BINARY_ZEROS::applyAsInt)
                .max()
                .orElse(0);

        List<Integer> bestPrimes = primes.stream()
                .filter(prime -> COUNT_BINARY_ZEROS.applyAsInt(prime) == maxZeros)
                .toList();

        return new AnalysisResult(
                limit,
                maxZeros,
                bestPrimes.get(0),
                bestPrimes.get(bestPrimes.size() - 1),
                bestPrimes
        );
    }

    public String formatPrimes(List<Integer> primes) {
        return primes.stream()
                .map(p -> p + " [" + Integer.toBinaryString(p) + "]")
                .collect(Collectors.joining(", "));
    }
}