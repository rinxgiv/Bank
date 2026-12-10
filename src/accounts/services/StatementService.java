package accounts.services;

import Account.BankAccount;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import currency.MoneyFormatter;
import transactions.Transaction;

@Singleton
public class StatementService {

    @Inject
    private MoneyFormatter moneyFormatter;

    public void printBalance(BankAccount account) {
        System.out.println("balance: " + moneyFormatter.format(account.getBalance(), account.getMena()));
    }

    public void printTransaction(Transaction transaction) {
        System.out.println(transaction.getCreatedAt() + " " + transaction.getType() + " "
                + transaction.getFromAccountNum() + " -> " + transaction.getToAccountNum()
                + " amount: " + moneyFormatter.format(transaction.getAmount(), transaction.getMena())
                + " fee: " + moneyFormatter.format(transaction.getFee(), transaction.getMena()));
    }
}
