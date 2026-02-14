package core;

import accounts.DefaultAccount;
import accounts.DepositAccount;
import accounts.LoanAccount;
import clients.Client;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Bank {
    private final Set<String> clientNames;
    private final Set<Integer> accountIds;

    {
        clientNames = new HashSet<>();
        accountIds = new HashSet<>();
    }

    public void addClient(Client client) {
        clientNames.add(client.getName());
        accountIds.addAll(client.getAccountIds());
        BlackBox.log("[Add client to bank] | client: " + client);
    }

    public void addAccount(DepositAccount account, @NotNull Client client) {
        client.addAccountId(account.getId());
        accountIds.add(account.getId());
        BlackBox.log("[Add account to bank] | account: " + account);
    }

    public void addAccount(LoanAccount account, @NotNull Client client) {
        client.addAccountId(account.getId());
        accountIds.add(account.getId());
        BlackBox.log("[Add account to bank] | account: " + account);
    }

    public void addAccount(DefaultAccount account, @NotNull Client client) {
        client.addAccountId(account.getId());
        accountIds.add(account.getId());
        BlackBox.log("[Add account to bank] | account: " + account);
    }

    public double defaultAssetsAmount(List<DefaultAccount> accounts) {
        return accounts.stream().filter(a -> accountIds.contains(a.getId())).mapToDouble(DefaultAccount::getBalance).sum();
    }

    public double depositAssetsAmount(List<DepositAccount> accounts) {
        return accounts.stream().filter(a -> accountIds.contains(a.getId())).mapToDouble(DepositAccount::getBalance).sum();
    }

    public double loanAssetsAmount(List<LoanAccount> accounts) {
        return accounts.stream().filter(a -> accountIds.contains(a.getId())).mapToDouble(LoanAccount::getBalance).sum();
    }

    public void processTransaction(DefaultAccount sourceAccount, DefaultAccount destinationAccount, double amount) {
        BlackBox.log("[Process transaction] | source: " + sourceAccount + "destination: " + destinationAccount + " amount: " + amount);
        sourceAccount.withdraw(amount);
        destinationAccount.deposit(amount);
    }

    public void timeMachineDefault(List<DefaultAccount> accounts, int days) {
        accounts.forEach(a -> a.timeMachine(days));
    }

    public void timeMachineDeposit(List<DepositAccount> accounts, int days) {
        accounts.forEach(a -> a.timeMachine(days));
    }

    public void timeMachineLoan(List<LoanAccount> accounts, int days) {
        accounts.forEach(a -> a.timeMachine(days));
    }
}