import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class BankDemo {
    private static final int ACCOUNT_COUNT = 200;
    private static final int THREAD_COUNT = 2_000;
    private static final int TRANSFERS_PER_THREAD = 10;
    private static final int MAX_INITIAL_BALANCE = 10_000;
    private static final int MAX_TRANSFER_AMOUNT = 500;

    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        Account[] accounts = new Account[ACCOUNT_COUNT];
        Random random = new Random();

        for (int i = 0; i < ACCOUNT_COUNT; i++) {
            accounts[i] = new Account(i, random.nextInt(MAX_INITIAL_BALANCE + 1));
        }

        long totalBefore = calculateTotal(accounts);

        Thread[] threads = new Thread[THREAD_COUNT];
        long startTime = System.nanoTime();

        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(() -> {
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    int fromIdx = rnd.nextInt(ACCOUNT_COUNT);
                    int toIdx = rnd.nextInt(ACCOUNT_COUNT);
                    int amount = rnd.nextInt(1, MAX_TRANSFER_AMOUNT + 1);
                    bank.transfer(accounts[fromIdx], accounts[toIdx], amount);
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        double elapsedMs = (System.nanoTime() - startTime) / 1_000_000.0;
        long totalAfter = calculateTotal(accounts);
        int negativeAccounts = countNegativeBalances(accounts);

        System.out.println("=== Lab 9 / Task 1: Concurrent Bank Transfers ===");
        System.out.println("Accounts: " + ACCOUNT_COUNT);
        System.out.println("Threads:  " + THREAD_COUNT + " (" + (THREAD_COUNT * TRANSFERS_PER_THREAD) + " transfer attempts)");
        System.out.println("Total before:      " + totalBefore);
        System.out.println("Total after:       " + totalAfter);
        System.out.println("Totals match:      " + (totalBefore == totalAfter));
        System.out.println("Negative balances: " + negativeAccounts);
        System.out.printf("Execution time:    %.3f ms%n", elapsedMs);
    }

    private static long calculateTotal(Account[] accounts) {
        long total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    private static int countNegativeBalances(Account[] accounts) {
        int count = 0;
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                count++;
            }
        }
        return count;
    }
}