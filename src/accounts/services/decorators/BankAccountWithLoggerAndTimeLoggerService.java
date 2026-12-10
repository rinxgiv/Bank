package accounts.services.decorators;

import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class BankAccountWithLoggerAndTimeLoggerService extends BankAccountWithLoggerService {

    @Inject
    private BankAccountWithLoggerWithTimeService bankAccountWithLoggerWithTimeService;

    @Override
    protected IBankAccountService getWrapped() {
        return bankAccountWithLoggerWithTimeService;
    }
}
