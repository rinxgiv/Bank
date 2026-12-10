package interest;

import Account.SavingAccount;
import com.google.inject.Singleton;

@Singleton
public class SavingInterestCalculatorService {

    private static final double INTEREST_RATE = 0.02;

    private static final double TAX_RATE = 0.15;

    public double calculateInterest(SavingAccount account) {
        return account.getBalance() * INTEREST_RATE;
    }

    public double calculateTax(double interest) {
        return interest * TAX_RATE;
    }

    public double calculateAmountToCredit(SavingAccount account) {
        double interest = calculateInterest(account);

        return interest - calculateTax(interest);
    }
}
