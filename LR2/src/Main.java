import accounts.DefaultAccount;
import accounts.DepositAccount;
import accounts.LoanAccount;
import assets.Bond;
import assets.Currency;
import assets.Share;
import clients.IndividualClient;
import clients.LegalClient;
import core.Bank;
import core.BlackBox;
import core.Transaction;

void main() {
    var bank = new Bank();

    var first_client = new IndividualClient("John", 487639768);
    var second_client = new IndividualClient("Mike", 323658964);
    var legal_client = new LegalClient("Money Laundering CJSC", List.of(first_client, second_client));

    bank.addClient(first_client);
    bank.addClient(second_client);
    bank.addClient(legal_client);

    bank.addAccount(new DefaultAccount(new Currency(), 1000), first_client);
    bank.addAccount(new LoanAccount(new Share(), 5000), second_client);
    bank.addAccount(new DepositAccount(new Bond(), 10000), legal_client);

    BlackBox.log(new BlackBox.Record("Assets amount", String.format("%.2f", bank.bankAssetsAmount())));
    BlackBox.log(new BlackBox.Record("Individual assets amount", String.format("%.2f", bank.getIndividualAssetsAmount())));
    BlackBox.log(new BlackBox.Record("Legal assets amount", String.format("%.2f", bank.getLegalAssetsAmount())));

    bank.timeMachine(365);
    bank.processTransaction(new Transaction(second_client.getAccounts().getFirst(), first_client.getAccounts().getFirst(), 500));
    bank.timeMachine(365);

    BlackBox.log(new BlackBox.Record("Assets amount", String.format("%.2f", bank.bankAssetsAmount())));
    BlackBox.log(new BlackBox.Record("Individual assets amount", String.format("%.2f", bank.getIndividualAssetsAmount())));
    BlackBox.log(new BlackBox.Record("Legal assets amount", String.format("%.2f", bank.getLegalAssetsAmount())));

    BlackBox.print();
}
