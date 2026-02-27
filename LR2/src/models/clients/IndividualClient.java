package models.clients;

import models.accounts.Account;

import java.util.List;

public class IndividualClient extends Client {
    private final int payerId;

    public IndividualClient(String name, int payerId, List<Account> accounts) {
        super(name, accounts);
        this.payerId = payerId;
    }

    public IndividualClient(String name, int payerId) {
        super(name);
        this.payerId = payerId;
    }

    public int getPayerId() {
        return payerId;
    }

    @Override
    public String toString() {
        return "IndividualClient{" +
                "payerId=" + payerId +
                ", key='" + name + '\'' +
                ", models.accounts=" + accounts +
                '}';
    }
}
