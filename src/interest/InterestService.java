package interest;

import Account.BankAccount;
import Account.SavingAccount;
import accounts.services.BankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import currency.MoneyFormatter;
import transfers.DepositTransferService;

import java.util.List;

@Singleton
public class InterestService {

    @Inject
    private BankAccountService bankAccountService;

    @Inject
    private SavingInterestCalculatorService savingInterestCalculatorService;

    @Inject
    private DepositTransferService depositTransferService;

    @Inject
    private MoneyFormatter moneyFormatter;

    public void applyInterest() {
        for (SavingAccount account : getSavingAccounts()) {
            double interest = savingInterestCalculatorService.calculateInterest(account);
            double tax = savingInterestCalculatorService.calculateTax(interest);
            double amountToCredit = savingInterestCalculatorService.calculateAmountToCredit(account);

            if (amountToCredit <= 0) {
                continue;
            }

            depositTransferService.deposit(account, amountToCredit);

            System.out.println("Interest " + account.getAccountnum()
                    + ": interest " + moneyFormatter.format(interest, account.getMena())
                    + ", tax " + moneyFormatter.format(tax, account.getMena())
                    + ", credited " + moneyFormatter.format(amountToCredit, account.getMena())
                    + ", balance " + moneyFormatter.format(account.getBalance(), account.getMena()));
        }
    }

    private List<SavingAccount> getSavingAccounts() {
        return bankAccountService.getBankAccounts().stream()
                .filter(account -> account instanceof SavingAccount)
                .map(account -> (SavingAccount) account)
                .toList();
    }
}
