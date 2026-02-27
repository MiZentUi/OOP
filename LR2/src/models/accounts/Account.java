package accounts;

import assets.IAsset;
import core.BlackBox;

public abstract class Account {
    protected final int id;
    protected double balance;
    protected IAsset asset;

    public Account(IAsset asset, double balance) {
        id = System.identityHashCode(this);
        this.asset = asset;
        this.balance = balance;
        BlackBox.log(new BlackBox.Record("Create account", "asset: " + asset + ", balance: " + balance));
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

    public abstract void timeMachine(int days);

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", balance=" + balance +
                ", asset=" + asset +
                '}';
    }
}
