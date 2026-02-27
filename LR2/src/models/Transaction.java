package core;

import accounts.Account;
import org.jetbrains.annotations.NotNull;

public record Transaction(Account sourceAccount, Account destinationAccount, double amount) {
    @Override
    public @NotNull String toString() {
        return "Transaction{" +
                "sourceAccount=" + sourceAccount +
                ", destinationAccount=" + destinationAccount +
                ", amount=" + amount +
                '}';
    }
}
