package observers.listeners;

import observers.Observer;
import transactions.TransactionEvent;

import java.util.Locale;

public class LargeTransactionListener implements Observer<TransactionEvent> {

    private final double limit;

    public LargeTransactionListener(double limit) {
        this.limit = limit;
    }

    @Override
    public void update(TransactionEvent event) {
        if (event.amount() < limit) {
            return;
        }

        String symbol = event.account().getMena().getSymbol();

        System.out.println(String.format(Locale.ROOT, "[WARNING] Large transaction %s %s: %.2f %s (limit %.2f %s)",
                event.type(), event.account().getAccountnum(), event.amount(), symbol, limit, symbol));
    }
}
