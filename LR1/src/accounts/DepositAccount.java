package accounts;

import core.BlackBox;

public class DepositAccount {
    private static final double DEPOSIT_RATIO = 0.0437 / 365;

    private final int id;
    private double balance;
    private final double assetRatio;

    public DepositAccount(int id, double assetRatio, double balance) {
        this.id = id;
        this.assetRatio = assetRatio;
        this.balance = balance;
        BlackBox.log("[Create account] | assetRatio: " + assetRatio + ", balance: " + balance);
    }

    public int getId() {
        return id;
    }

    public double getBalance() {
        return balance;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public void timeMachine(int days) {
        balance *= Math.pow(1 + assetRatio + DEPOSIT_RATIO, days);
        BlackBox.log("[Time machine] | days: " + days + " this: " + this);
    }

    @Override
    public String toString() {
        return "DepositAccount{" +
                "id=" + id +
                ", balance=" + balance +
                ", assetRatio=" + assetRatio +
                '}';
    }
}
