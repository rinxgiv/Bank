package serializers;

import Account.BankAccount;
import com.google.inject.Singleton;

/**
 * Ruční JSON serializace bez knihovny; serializeAll používá výchozí implementaci ze Serializer.
 */
@Singleton
public class AccountNumberJsonSerializer implements Serializer {

    @Override
    public String serialize(BankAccount account) {
        return "{\"accountNumber\": \"" + account.getAccountnum() + "\"}";
    }
}
