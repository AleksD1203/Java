import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ProducerConsumerDemo {
    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCER_COUNT = 5;
    private static final int TRANSFER_COUNT = 2;
    private static final int MESSAGES_TO_READ = 100;

    public static void main(String[] args) throws InterruptedException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        RingBuffer<String> firstBuffer = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> secondBuffer = new RingBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            final int producerId = i;
            Thread producer = new Thread(() -> {
                int msgIndex = 1;
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        String message = "Потік № " + producerId + " згенерував повідомлення " + msgIndex++;
                        firstBuffer.put(message);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "Producer-" + producerId);
            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= TRANSFER_COUNT; i++) {
            final int workerId = i;
            Thread worker = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        String source = firstBuffer.take();
                        String transferred = "Потік № " + workerId + " переклав повідомлення: [" + source + "]";
                        secondBuffer.put(transferred);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "Transfer-" + workerId);
            worker.setDaemon(true);
            worker.start();
        }

        System.out.println("=== Lab 9 / Task 2: Producer-Consumer (RingBuffer) ===");
        for (int i = 1; i <= MESSAGES_TO_READ; i++) {
            String message = secondBuffer.take();
            System.out.printf("%3d. %s%n", i, message);
        }
        System.out.println("Done: read " + MESSAGES_TO_READ + " messages.");
    }
}