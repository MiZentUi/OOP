package models.accounts;

import models.assets.Asset;
import core.BlackBox;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    protected final int id;
    protected double balance;
    protected Asset asset;
    private final List<String> notifications;

    public Account(Asset asset, double balance) {
        id = System.identityHashCode(this);
        this.asset = asset;
        this.balance = balance;
        notifications = new ArrayList<>();
        BlackBox.log(new BlackBox.Record<>("Create account", "asset: " + asset + ", balance: " + balance));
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
        balance *= Math.pow(1 + asset.getDayRatio(), days);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", balance=" + balance +
                ", asset=" + asset +
                '}';
    }
}
