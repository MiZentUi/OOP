package core;

import models.Account;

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

    public void notify(Account sourceAccount, Account destinationAccount, double amount) {
        var sourceNotification = "[Transaction] Account withdraw " + amount + CommissionCalculator.getCommission(amount);
        var destinationNotification = "[Transaction] Account deposit " + amount;
        sourceAccount.notify(sourceNotification);
        destinationAccount.notify(destinationNotification);
        notifications.add(sourceNotification);
        notifications.add(destinationNotification);
    }
}