package accounts.services.decorators;

import com.google.inject.Singleton;

import java.time.LocalTime;

@Singleton
public class BankAccountWithLoggerWithTimeService extends BankAccountWithLoggerService {

    @Override
    protected void logStart() {
        System.out.println("Create Bank Account started, " + LocalTime.now());
    }

    @Override
    protected void logEnd() {
        System.out.println("Create Bank Account finished, " + LocalTime.now());
    }
}
