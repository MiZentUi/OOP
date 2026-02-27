package core;

import models.Employee;
import models.Transaction;
import models.accounts.Account;
import models.clients.Client;
import models.clients.IndividualClient;
import models.clients.LegalClient;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Bank {
    private final Set<Client> clients;
    private final Set<Account> accounts;
    private double balance;
    private final CommissionCalculator commissionCalculator;
    private final JobDepartment jobDepartment;
    private final NotificationService notificationService;

    public Bank(JobDepartment jobDepartment, NotificationService notificationService) {
        clients = new HashSet<>();
        accounts = new HashSet<>();
        commissionCalculator = new CommissionCalculator();
        this.jobDepartment = jobDepartment;
        this.notificationService = notificationService;
    }

    public double getBalance() {
        return balance;
    }

    public void hire(List<Employee> employees) {
        jobDepartment.hire(employees);
    }

    public void addClient(Client client) {
        clients.add(client);
        accounts.addAll(client.getAccounts());
        BlackBox.log(new BlackBox.Record<>("Add client to bank", "client: " + client));
    }

    public void addAccount(Account account, Client client) {
        client.addAccount(account);
        accounts.add(account);
        BlackBox.log(new BlackBox.Record<>("Add account to bank", "account: " + account));
    }

    public double bankAssetsAmount() {
        return accounts.stream().mapToDouble(Account::getBalance).sum();
    }

    public double getIndividualAssetsAmount() {
        return clients.stream().filter(c -> c instanceof IndividualClient)
                .map(Client::getAccounts).flatMap(List::stream).mapToDouble(Account::getBalance).sum();
    }

    public double getLegalAssetsAmount() {
        return clients.stream().filter(c -> c instanceof LegalClient)
                .map(Client::getAccounts).flatMap(List::stream).mapToDouble(Account::getBalance).sum();
    }

    public void processTransaction(Transaction<Account> transaction) {
        BlackBox.log(new BlackBox.Record<>("Process transaction", "transaction: " + transaction));
        var commission = commissionCalculator.getCommission(transaction.amount());
        transaction.source().withdraw(transaction.amount() + commission);
        balance += commission;
        transaction.destination().deposit(transaction.amount());
        notificationService.notify(transaction, commissionCalculator);
    }

    public void timeMachine(int days) {
        for (var account : accounts) {
            account.timeMachine(days);
        }
        jobDepartment.paySalariesByJobTitle(10000.0 / 30 * days);
        BlackBox.log(new BlackBox.Record<>("Time machine", "days: " + days));
    }
}