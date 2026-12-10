package observers.listeners;

import observers.Observer;
import transactions.TransactionEvent;

import java.util.Locale;

public class TransactionLogListener implements Observer<TransactionEvent> {

    @Override
    public void update(TransactionEvent event) {
        String symbol = event.account().getMena().getSymbol();

        System.out.println(String.format(Locale.ROOT, "[LOG] %s %s: %.2f %s, new balance %.2f %s",
                event.type(), event.account().getAccountnum(), event.amount(), symbol, event.newBalance(), symbol));
    }
}
