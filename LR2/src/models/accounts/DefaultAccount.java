package models.accounts;

import models.assets.Asset;

public class DefaultAccount extends Account {
    public DefaultAccount(Asset asset, double balance) {
        super(asset, balance);
    }

    @Override
    public String toString() {
        return "DefaultAccount{" +
                "id=" + id +
                ", balance=" + balance +
                ", asset=" + asset +
                '}';
    }
}
