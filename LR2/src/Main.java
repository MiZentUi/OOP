import core.JobDepartment;
import core.NotificationService;
import models.Employee;
import models.accounts.Account;
import models.accounts.DefaultAccount;
import models.accounts.DepositAccount;
import models.accounts.LoanAccount;
import models.assets.Bond;
import models.assets.Currency;
import models.assets.Share;
import models.clients.IndividualClient;
import models.clients.LegalClient;
import core.Bank;
import core.BlackBox;
import models.Transaction;

import java.util.List;

class Main {
    void main() {
        var jobDepartment = new JobDepartment();
        var notificationService = new NotificationService();
        var bank = new Bank(jobDepartment, notificationService);

        var firstEmployee = new Employee("Pinkman", "Chief of money laundering");
        var secondEmployee = new Employee("Walter", "Chief meth cook");
        var employees = List.of(firstEmployee, secondEmployee);

        jobDepartment.hire(employees);
        BlackBox.log(new BlackBox.Record<>("Employees", jobDepartment.getEmployees().toString()));

        var first_client = new IndividualClient("John", 487639768);
        var second_client = new IndividualClient("Mike", 323658964);
        var legal_client = new LegalClient("Money Laundering CJSC", List.of(first_client, second_client));

        bank.addClient(first_client);
        bank.addClient(second_client);
        bank.addClient(legal_client);

        bank.addAccount(new DefaultAccount(new Currency(), 1000), first_client);
        bank.addAccount(new LoanAccount(new Share(), 5000), second_client);
        bank.addAccount(new DepositAccount(new Bond(), 10000), legal_client);

        BlackBox.log(new BlackBox.Record<>("Assets amount", String.format("%.2f", bank.bankAssetsAmount())));
        BlackBox.log(new BlackBox.Record<>("Individual assets amount",
                String.format("%.2f", bank.getIndividualAssetsAmount())));
        BlackBox.log(new BlackBox.Record<>("Legal assets amount", String.format("%.2f", bank.getLegalAssetsAmount())));

        bank.timeMachine(365);
        bank.processTransaction(new Transaction<Account>(second_client.getAccounts().getFirst(),
                first_client.getAccounts().getFirst(), 500));
        bank.timeMachine(365);

        BlackBox.log(new BlackBox.Record<>("Assets amount", String.format("%.2f", bank.bankAssetsAmount())));
        BlackBox.log(new BlackBox.Record<>("Individual assets amount",
                String.format("%.2f", bank.getIndividualAssetsAmount())));
        BlackBox.log(new BlackBox.Record<>("Legal assets amount", String.format("%.2f", bank.getLegalAssetsAmount())));

        notificationService.getNotifications().forEach(n -> BlackBox.log(new BlackBox.Record<>("Notification", n)));

        BlackBox.print();
    }
}