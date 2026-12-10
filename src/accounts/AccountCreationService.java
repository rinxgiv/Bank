package accounts;

import Account.BankAccount;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import notifiers.Notifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Singleton
public class AccountCreationService {

    @Inject
    private Notifiers notifier;

    public record AccountRequest(String accountType, Supplier<? extends BankAccount> creator) {
    }

    public List<BankAccount> createAccounts(AccountRequest... requests) {
        for (AccountRequest request : requests) {
            notifier.notify("vytvarim ucet " + request.accountType());
        }

        List<BankAccount> accounts = new ArrayList<>();

        for (AccountRequest request : requests) {
            accounts.add(request.creator().get());
        }

        for (BankAccount account : accounts) {
            notifier.notify("vytvoril jsem ucet " + account.getAccountType()
                    + " (" + account.getAccountnum() + ")");
        }

        return accounts;
    }

}
