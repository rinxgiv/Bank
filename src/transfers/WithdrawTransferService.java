package transfers;

import Account.BankAccount;
import Account.BusinessAccount;
import Account.StudentAccount;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import factory.TransactionFactory;
import transactions.TransactionEvent;
import transactions.TransactionType;

@Singleton
public class WithdrawTransferService {

    private static final double BUSINESS_ACCOUNT_SERVICE_FEE = 0.01;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private TransactionFactory transactionFactory;

    @Inject
    private TransferService transferService;

    public void withdraw(BankAccount account, double amount) {
        double newBalance = account.getBalance() - amount;
        double serviceFee = 0;

        if (account instanceof BusinessAccount) {
            serviceFee = amount * BUSINESS_ACCOUNT_SERVICE_FEE;

            newBalance -= serviceFee;
        }

        if (newBalance < getWithDrawLimit(account)) {
            throw new IllegalArgumentException("Cannot subtract negative amount");
        }

        account.setBalance(newBalance);

        transferLoggerService.log(transactionFactory.createWithdraw(account, amount, serviceFee));

        transferService.notifyObservers(new TransactionEvent(TransactionType.WITHDRAW, account, amount, newBalance));
    }

    private int getWithDrawLimit(BankAccount account) {
        if (account instanceof StudentAccount) {
            return -5000;
        }

        return 0;
    }

}