package accounts.services.decorators;

import Account.BankAccount;
import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import people.Owner;

import java.util.List;

@Singleton
public class BankAccountWithLoggerService implements IBankAccountService {

    @Inject
    private BankAccountService bankAccountService;

    protected IBankAccountService getWrapped() {
        return bankAccountService;
    }

    @Override
    public BankAccount createCurrentAccount(Owner owner, double balance) {
        logStart();
        BankAccount bankAccount = getWrapped().createCurrentAccount(owner, balance);
        logEnd();

        return bankAccount;
    }

    @Override
    public BankAccount createStudentAccount(Owner owner, double balance, String school) {
        logStart();
        BankAccount bankAccount = getWrapped().createStudentAccount(owner, balance, school);
        logEnd();

        return bankAccount;
    }

    @Override
    public BankAccount createSavingAccount(Owner owner) {
        logStart();
        BankAccount bankAccount = getWrapped().createSavingAccount(owner);
        logEnd();

        return bankAccount;
    }

    @Override
    public BankAccount createBusinessAccount(Owner owner, double balance) {
        logStart();
        BankAccount bankAccount = getWrapped().createBusinessAccount(owner, balance);
        logEnd();

        return bankAccount;
    }

    @Override
    public List<BankAccount> getBankAccounts() {
        return getWrapped().getBankAccounts();
    }

    protected void logStart() {
        System.out.println("Create Bank Account started");
    }

    protected void logEnd() {
        System.out.println("Create Bank Account finished");
    }
}
