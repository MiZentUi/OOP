package models;

import core.BlackBox;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private static final double RATIO = 0.0437 / 365;

    private final int id;
    private double balance;
    private final double assetRatio;
    private final List<String> notifications;

    public Account(int id, double assetRatio, double balance) {
        this.id = id;
        this.assetRatio = assetRatio;
        this.balance = balance;
        notifications = new ArrayList<>();
        BlackBox.log("[Create account] | assetRatio: " + assetRatio + ", balance: " + balance);
    }

    public int getId() {
        return id;
    }

    public double getBalance() {
        return balance;
    }

    public List<String> getNotifications() {
        return notifications;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public void notify(String notification) {
        notifications.add(notification);
    }

    public void timeMachine(int days) {
        balance *= Math.pow(1 + assetRatio + RATIO, days);
        BlackBox.log("[Time machine] | days: " + days + " this: " + this);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", balance=" + balance +
                ", assetRatio=" + assetRatio +
                '}';
    }
}
