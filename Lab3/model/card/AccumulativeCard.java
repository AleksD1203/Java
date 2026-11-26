package model.card;

import java.time.LocalDate;

public class AccumulativeCard extends TravelCard {
    private double balance;

    public AccumulativeCard(String id, double initialBalance) {
        super(id, CardCategory.REGULAR, CardType.ACCUMULATIVE);
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Top-up amount must be positive");
        }
        balance += amount;
    }

    @Override
    public boolean use(LocalDate currentDate, double fare) {
        if (balance < fare) {
            return false;
        }
        balance -= fare;
        return true;
    }

    @Override
    public String getDetails() {
        return String.format("balance: %.2f", balance);
    }
}
