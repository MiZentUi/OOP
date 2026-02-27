package core;

import models.Account;
import models.Client;

import java.util.List;

public class Bank {
    private int clientsCount;
    private int accountsCount;
    private double balance;

    {
        clientsCount = 0;
        accountsCount = 0;
        balance = 0;
    }

    public void addClient(Client client) {
        clientsCount++;
        accountsCount += client.getAccountsCount();
        BlackBox.log("[Add client to bank] | client: " + client + " clientsCount: " + clientsCount);
    }

    public void addAccount(Account account, Client client) {
        client.addAccount(account.getId());
        accountsCount++;
        BlackBox.log("[Add account to bank] | account: " + account + " accountsCount: " + accountsCount);
    }

    public double assetsAmount(List<Account> accounts) {
        return accounts.stream().mapToDouble(Account::getBalance).sum() + balance;
    }

    public void processTransaction(Account sourceAccount, Account destinationAccount, double amount, NotificationService notificationService) {
        BlackBox.log("[Process transaction] | source: " + sourceAccount + " destination: " + destinationAccount + " amount: " + amount);
        var commission = CommissionCalculator.getCommission(amount);
        sourceAccount.withdraw(amount + commission);
        balance += commission;
        destinationAccount.deposit(amount);
        notificationService.notify(sourceAccount, destinationAccount, amount);
    }

    public void timeMachine(List<Account> accounts, int days) {
        accounts.forEach(a -> a.timeMachine(days));
    }
}