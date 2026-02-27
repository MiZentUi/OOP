package accounts;

import assets.IAsset;

public class DefaultAccount extends Account {
    public DefaultAccount(IAsset asset, double balance) {
        super(asset, balance);
    }

    @Override
    public void timeMachine(int days) {
        balance *= Math.pow(1 + asset.getDayRatio(), days);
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
