import core.JobDepartment;
import core.NotificationService;
import models.*;
import core.Bank;
import core.BlackBox;

import java.util.List;

public class Main {
    void main() {
        var bank = new Bank();
        var jobDepartment = new JobDepartment("Jobs");
        var notificationService = new NotificationService();

        var firstEmployee = new Employee("Pinkman", "Chief of money laundering");
        var secondEmployee = new Employee("Walter", "Chief meth cook");
        var employees = List.of(firstEmployee, secondEmployee);

        jobDepartment.hire(employees);
        jobDepartment.paySalariesByJobTitle(employees, 10000);

        BlackBox.log("[Employees] | " + jobDepartment.getEmployeesCount());

        var firstClient = new Client("Saul");
        var secondClient = new Client("Mike");

        bank.addClient(firstClient);
        bank.addClient(secondClient);

        var first_account = new Account(1, new Currency().getDayRatio(), 1000);
        var second_account = new Account(2, new Currency().getDayRatio(), 1000);

        bank.addAccount(first_account, firstClient);
        bank.addAccount(second_account, secondClient);

        BlackBox.log("[Assets amount] | " + String.format("%.2f", bank.assetsAmount(List.of(first_account))));

        bank.timeMachine(List.of(first_account), 365);
        bank.processTransaction(first_account, first_account, 500, notificationService);
        bank.timeMachine(List.of(first_account), 365);

        BlackBox.log("[Assets amount] | " + String.format("%.2f", bank.assetsAmount(List.of(first_account))));

        notificationService.getNotifications().forEach(n -> BlackBox.log("[Notification] | " + n));

        BlackBox.print();
    }
}