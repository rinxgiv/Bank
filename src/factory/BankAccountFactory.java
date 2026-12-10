package factory;

import Account.BankAccount;
import Account.BusinessAccount;
import Account.CurrentAccount;
import Account.Mena;
import Account.SavingAccount;
import Account.StudentAccount;
import accounts.services.AccountNumberGenerator;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import notifiers.Notifiers;
import people.Owner;

import java.util.UUID;

@Singleton
public class BankAccountFactory {

    private static final Mena DEFAULT_MENA = Mena.CZK;

    @Inject
    private AccountNumberGenerator accountNumberGenerator;

    @Inject
    private Notifiers notifier;

    public CurrentAccount createCurrentAccount(Owner owner, double balance) {
        return createCurrentAccount(owner, balance, DEFAULT_MENA);
    }

    public CurrentAccount createCurrentAccount(Owner owner, double balance, Mena mena) {
        CurrentAccount currentAccount = new CurrentAccount(owner, balance);
        initBankAccount(currentAccount, mena);
        return currentAccount;
    }

    public StudentAccount createStudentAccount(Owner owner, double balance, String school) {
        return createStudentAccount(owner, balance, school, DEFAULT_MENA);
    }

    public StudentAccount createStudentAccount(Owner owner, double balance, String school, Mena mena) {
        StudentAccount studentAccount = new StudentAccount(owner, null, balance, school);
        initBankAccount(studentAccount, mena);
        return studentAccount;
    }

    public SavingAccount createSavingAccount(Owner owner) {
        return createSavingAccount(owner, DEFAULT_MENA);
    }

    public SavingAccount createSavingAccount(Owner owner, Mena mena) {
        SavingAccount savingAccount = new SavingAccount(owner);
        initBankAccount(savingAccount, mena);
        return savingAccount;
    }

    public BusinessAccount createBusinessAccount(Owner owner, double balance) {
        return createBusinessAccount(owner, balance, DEFAULT_MENA);
    }

    public BusinessAccount createBusinessAccount(Owner owner, double balance, Mena mena) {
        BusinessAccount businessAccount = new BusinessAccount(owner, balance);
        initBankAccount(businessAccount, mena);
        return businessAccount;
    }

    private void initBankAccount(BankAccount bankAccount, Mena mena) {
        bankAccount.setUuid(UUID.randomUUID().toString());
        bankAccount.setAccountnum(accountNumberGenerator.generate());
        bankAccount.setNotifier(notifier);
        bankAccount.setMena(mena);
    }

}
