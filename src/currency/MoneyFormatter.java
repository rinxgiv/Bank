package currency;

import Account.Mena;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.Locale;

@Singleton
public class MoneyFormatter {

    private static final Mena PREPOCET_NA = Mena.USD;

    private static final Mena ZALOZNI_MENA = Mena.CZK;

    @Inject
    private ExchangeRateService exchangeRateService;

    public String format(double amount, Mena mena) {
        Mena target = mena == PREPOCET_NA ? ZALOZNI_MENA : PREPOCET_NA;

        if (target == mena) {
            return formatAmount(amount, mena);
        }

        double converted = exchangeRateService.convert(amount, mena, target);

        return formatAmount(amount, mena) + " (" + formatAmount(converted, target) + ")";
    }

    private String formatAmount(double amount, Mena mena) {
        return String.format(Locale.ROOT, "%.2f %s", amount, mena.getSymbol());
    }
}
