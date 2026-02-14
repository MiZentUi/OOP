package core;

import accounts.Account;
import clients.Client;
import clients.IndividualClient;
import clients.LegalClient;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Bank {
        private final Set<Client> clients;
        private final Set<Account> accounts;

        {
            clients = new HashSet<>();
            accounts = new HashSet<>();
        }

        public void addClient(Client client) {
            clients.add(client);
            accounts.addAll(client.getAccounts());
            BlackBox.log(new BlackBox.Record("Add client to bank", "client: " + client));
        }

        public void addAccount(Account account, @NotNull Client client) {
            client.addAccount(account);
            accounts.add(account);
            BlackBox.log(new BlackBox.Record("Add account to bank", "account: " + account));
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

        public void processTransaction(@NotNull Transaction transaction) {
            BlackBox.log(new BlackBox.Record("Process transaction", "transaction: " + transaction));
            transaction.sourceAccount().withdraw(transaction.amount());
            transaction.destinationAccount().deposit(transaction.amount());
        }

        public void timeMachine(int days) {
            for (var account : accounts) {
                account.timeMachine(days);
            }
            BlackBox.log(new BlackBox.Record("Time machine", "days: " + days));
        }
    }