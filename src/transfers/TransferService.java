package transfers;

import Account.BankAccount;
import Account.BusinessAccount;
import currency.ExchangeRateService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import factory.TransactionFactory;
import observers.Observer;
import observers.Subject;
import transactions.TransactionEvent;
import transactions.TransactionType;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class TransferService implements Subject<TransactionEvent> {

    private static final double BUSINESS_ACCOUNT_TRANSFER_FEE = 0.003;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private TransactionFactory transactionFactory;

    @Inject
    private ExchangeRateService exchangeRateService;

    private final List<Observer<TransactionEvent>> observers = new ArrayList<>();

    @Override
    public void subscribe(Observer<TransactionEvent> observer) {
        observers.add(observer);
    }

    @Override
    public void unsubscribe(Observer<TransactionEvent> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(TransactionEvent event) {
        for (Observer<TransactionEvent> observer : observers) {
            observer.update(event);
        }
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Account must not be null");
        }

        if (from == to) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        double fee = 0;
        if (from instanceof BusinessAccount) {
            fee = amount * BUSINESS_ACCOUNT_TRANSFER_FEE;
        }

        double totalWithdrawn = amount + fee;

        if (from.getBalance() < totalWithdrawn) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        from.setBalance(from.getBalance() - totalWithdrawn);
        double received = exchangeRateService.convert(amount, from.getMena(), to.getMena());
        to.setBalance(to.getBalance() + received);

        transferLoggerService.log(transactionFactory.createTransfer(from, to, amount, fee));

        notifyObservers(new TransactionEvent(TransactionType.TRANSFER, from, amount, from.getBalance()));
    }

}
