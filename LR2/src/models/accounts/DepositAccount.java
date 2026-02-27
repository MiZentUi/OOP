package models.accounts;

import models.assets.Asset;

public class DepositAccount extends Account {
    private static final double DEPOSIT_RATIO = 0.0437 / 365;

    public DepositAccount(Asset asset, double balance) {
        super(asset, balance);
    }

    @Override
    public void timeMachine(int days) {
        balance *= Math.pow(1 + asset.getDayRatio() + DEPOSIT_RATIO, days);
    }

    @Override
    public String toString() {
        return "DepositAccount{" +
                "id=" + id +
                ", balance=" + balance +
                ", asset=" + asset +
                '}';
    }
}
