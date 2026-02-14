package clients;

import accounts.Account;
import core.BlackBox;

import java.util.ArrayList;
import java.util.List;

public abstract class Client {
    protected final String name;
    protected final List<Account> accounts;

    public Client(String name) {
        this.name = name;
        accounts = new ArrayList<>();
        BlackBox.log(new BlackBox.Record("Create client", "name: " + name));
    }

    public Client(String name, List<Account> accounts) {
        this.name = name;
        this.accounts = accounts;
        BlackBox.log(new BlackBox.Record("Create client", "name: " + name + ", accounts: " + accounts));
    }

    public String getName() {
        return name;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void addAccount(Account account) {
        accounts.add(account);
        BlackBox.log(new BlackBox.Record("Add account to client", "account: " + account));
    }

    @Override
    public String toString() {
        return "Client{" +
                "name='" + name + '\'' +
                ", accounts=" + accounts +
                '}';
    }
}
