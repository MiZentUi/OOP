package accounts;

import core.BlackBox;

public class DefaultAccount {
    private final int id;
    private double balance;
    private final double assetRatio;

    public DefaultAccount(int id, double assetRatio, double balance) {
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
        balance *= Math.pow(1 + assetRatio, days);
        BlackBox.log("[Time machine] | days: " + days + " this: " + this);
    }

    @Override
    public String toString() {
        return "DefaultAccount{" +
                "id=" + id +
                ", balance=" + balance +
                ", assetRatio=" + assetRatio +
                '}';
    }
}
