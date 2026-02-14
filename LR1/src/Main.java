import accounts.DefaultAccount;
import accounts.DepositAccount;
import accounts.LoanAccount;
import assets.Bond;
import assets.Currency;
import assets.Share;
import clients.Client;
import core.Bank;
import core.BlackBox;

void main() {
    var bank = new Bank();

    var firstClient = new Client("John");
    var secondClient = new Client("Mike");
    var thirdClient = new Client("Mike");

    bank.addClient(firstClient);
    bank.addClient(secondClient);

    var defaultAccount = new DefaultAccount(1, new Currency().getDayRatio(), 1000);
    var defaultAccount2 = new DefaultAccount(2, new Currency().getDayRatio(), 1000);
    var loanAccount = new LoanAccount(3, new Share().getDayRatio(), 5000);
    var depositAccount = new DepositAccount(4, new Bond().getDayRatio(), 5000);

    bank.addAccount(defaultAccount, firstClient);
    bank.addAccount(defaultAccount2, secondClient);
    bank.addAccount(loanAccount, secondClient);
    bank.addAccount(depositAccount, thirdClient);

    BlackBox.log("[Default assets amount] | " + String.format("%.2f", bank.defaultAssetsAmount(List.of(defaultAccount))));
    BlackBox.log("[Loan assets amount] | " + String.format("%.2f", bank.loanAssetsAmount(List.of(loanAccount))));
    BlackBox.log("[Deposit assets amount] | " + String.format("%.2f", bank.depositAssetsAmount(List.of(depositAccount))));

    bank.timeMachineDefault(List.of(defaultAccount), 365);
    bank.timeMachineLoan(List.of(loanAccount), 365);
    bank.timeMachineDeposit(List.of(depositAccount), 365);

    bank.processTransaction(defaultAccount, defaultAccount, 500);

    bank.timeMachineDefault(List.of(defaultAccount), 365);
    bank.timeMachineLoan(List.of(loanAccount), 365);
    bank.timeMachineDeposit(List.of(depositAccount), 365);

    BlackBox.log("[Default assets amount] | " + String.format("%.2f", bank.defaultAssetsAmount(List.of(defaultAccount))));
    BlackBox.log("[Loan assets amount] | " + String.format("%.2f", bank.loanAssetsAmount(List.of(loanAccount))));
    BlackBox.log("[Deposit assets amount] | " + String.format("%.2f", bank.depositAssetsAmount(List.of(depositAccount))));

    BlackBox.print();
}