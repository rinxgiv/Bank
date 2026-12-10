package transfers;

import Account.BankAccount;
import Account.StudentAccount;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import factory.TransactionFactory;
import transactions.TransactionEvent;
import transactions.TransactionType;

@Singleton
public class DepositTransferService {

    private static final double STUDENT_ACCOUNT_DEPOSIT_BONUS = 0.005;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private TransactionFactory transactionFactory;

    @Inject
    private TransferService transferService;

    public void deposit(BankAccount bankAccount, double amount) {
        double newBalance = bankAccount.getBalance() + amount;

        if (bankAccount instanceof StudentAccount) {
            double depositBonus = amount * STUDENT_ACCOUNT_DEPOSIT_BONUS;

            newBalance += depositBonus;
        }

        bankAccount.setBalance(newBalance);

        transferLoggerService.log(transactionFactory.createDeposit(bankAccount, amount));

        transferService.notifyObservers(new TransactionEvent(TransactionType.DEPOSIT, bankAccount, amount, newBalance));
    }

}
