package transactions;

import Account.BankAccount;

public record TransactionEvent(TransactionType type, BankAccount account, double amount, double newBalance) {
}
