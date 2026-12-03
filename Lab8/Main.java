import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

public class Main {
    private static final int ARRAY_SIZE = 1_000_000;
    private static final int MAX_VALUE = 100;

    public static void main(String[] args) {
        int[] data = generateArray(ARRAY_SIZE, MAX_VALUE);

        System.out.println("=== Lab 8: ForkJoin Array Sum ===");
        System.out.println("Array size: " + ARRAY_SIZE);
        System.out.println("Value range: 0.." + MAX_VALUE);
        System.out.println("First 10 elements: " + Arrays.toString(Arrays.copyOf(data, 10)));

        long fjStart = System.nanoTime();
        long forkJoinSum;
        int parallelism;
        try (ForkJoinPool pool = new ForkJoinPool()) {
            parallelism = pool.getParallelism();
            forkJoinSum = pool.invoke(new ArraySumTask(data, 0, data.length));
        }
        double fjTimeMs = (System.nanoTime() - fjStart) / 1_000_000.0;

        long seqStart = System.nanoTime();
        long sequentialSum = sumSequential(data);
        double seqTimeMs = (System.nanoTime() - seqStart) / 1_000_000.0;

        System.out.println("\nForkJoinPool parallelism: " + parallelism);
        System.out.printf("ForkJoin sum:   %d (%.3f ms)%n", forkJoinSum, fjTimeMs);
        System.out.printf("Sequential sum: %d (%.3f ms)%n", sequentialSum, seqTimeMs);
        System.out.println("Results match:  " + (forkJoinSum == sequentialSum));
    }

    private static int[] generateArray(int size, int maxInclusive) {
        Random random = new Random();
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(maxInclusive + 1);
        }
        return array;
    }

    private static long sumSequential(int[] array) {
        long sum = 0;
        for (int value : array) {
            sum += value;
        }
        return sum;
    }
}