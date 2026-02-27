package models.accounts;

import models.assets.Asset;

public class LoanAccount extends Account {
    public static final double LOAN_RATIO = 0.18 / 365;

    public LoanAccount(Asset asset, double balance) {
        super(asset, balance);
    }

    @Override
    public void timeMachine(int days) {
        balance *= Math.pow(1 - (asset.getDayRatio() + LOAN_RATIO), days);
    }

    @Override
    public String toString() {
        return "LoanAccount{" +
                "id=" + id +
                ", balance=" + balance +
                ", asset=" + asset +
                '}';
    }
}
