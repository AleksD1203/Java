public class Account {
    private final int id;
    private int balance;

    public Account(int id, int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized int getBalance() {
        return balance;
    }

    public synchronized void withdraw(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Withdraw amount cannot be negative.");
        }
        if (balance < amount) {
            throw new IllegalStateException("Insufficient funds on account " + id);
        }
        balance -= amount;
    }

    public synchronized void deposit(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Deposit amount cannot be negative.");
        }
        balance += amount;
    }
}