package models;

import core.BlackBox;

import java.util.ArrayList;
import java.util.List;

public class Client {
    private final String name;
    private int accountsCount;

    public Client(String name) {
        this.name = name;
        accountsCount = 0;
        BlackBox.log("[Create client] | name: " + name);
    }

    public String getName() {
        return name;
    }

    public int getAccountsCount() {
        return accountsCount;
    }

    public void addAccount(int accountId) {
        accountsCount++;
        BlackBox.log("[Add account to client] | accountId: " + accountId + " accountsCount: " + accountId);
    }

    @Override
    public String toString() {
        return "Client{" +
                "name='" + name + '\'' +
                ", accountsCount=" + accountsCount +
                '}';
    }
}
