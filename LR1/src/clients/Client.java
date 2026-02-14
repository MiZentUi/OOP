package clients;

import core.BlackBox;

import java.util.ArrayList;
import java.util.List;

public class Client {
    private final String name;
    private final List<Integer> accountIds;

    public Client(String name) {
        this.name = name;
        accountIds = new ArrayList<>();
        BlackBox.log("[Create client] | name: " + name);
    }

    public String getName() {
        return name;
    }

    public List<Integer> getAccountIds() {
        return accountIds;
    }

    public void addAccountId(int accountId) {
        accountIds.add(accountId);
        BlackBox.log("[Add account to client] | accountId: " + accountId);
    }

    @Override
    public String toString() {
        return "Client{" +
                "name='" + name + '\'' +
                ", accountIds=" + accountIds +
                '}';
    }
}
