package core;

import models.Transaction;
import models.accounts.Account;

import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private final List<String> notifications;

    public NotificationService() {
        this.notifications = new ArrayList<>();
    }

    public List<String> getNotifications() {
        return notifications;
    }

    public void notify(Transaction<Account> transaction, CommissionCalculator commissionCalculator) {
        var sourceNotification = "[Transaction] Account withdraw " + transaction.amount() + commissionCalculator.getCommission(transaction.amount());
        var destinationNotification = "[Transaction] Account deposit " + transaction.amount();
        transaction.source().notify(sourceNotification);
        transaction.destination().notify(destinationNotification);
        notifications.add(sourceNotification);
        notifications.add(destinationNotification);
    }
}