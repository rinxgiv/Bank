package currency;

import Account.Mena;
import com.google.inject.Singleton;

import java.util.EnumMap;
import java.util.Map;

@Singleton
public class ExchangeRateService {

    private static final Map<Mena, Double> CZK_PER_UNIT = new EnumMap<>(Map.of(
            Mena.CZK, 1.0,
            Mena.USD, 22.0,
            Mena.EUR, 25.0
    ));

    public double convert(double amount, Mena from, Mena to) {
        if (from == to) {
            return amount;
        }

        return amount * getRate(from) / getRate(to);
    }

    private double getRate(Mena mena) {
        Double rate = CZK_PER_UNIT.get(mena);

        if (rate == null) {
            throw new IllegalArgumentException("Missing exchange rate for " + mena);
        }

        return rate;
    }
}
