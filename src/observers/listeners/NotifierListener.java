package observers.listeners;

import notifiers.Notifiers;
import observers.Observer;
import transactions.TransactionEvent;

import java.util.Locale;

public class NotifierListener implements Observer<TransactionEvent> {

    private final Notifiers notifier;

    public NotifierListener(Notifiers notifier) {
        this.notifier = notifier;
    }

    @Override
    public void update(TransactionEvent event) {
        String symbol = event.account().getMena().getSymbol();

        notifier.notify(String.format(Locale.ROOT, "%s of %.2f %s on account %s, balance %.2f %s",
                event.type(), event.amount(), symbol, event.account().getAccountnum(), event.newBalance(), symbol));
    }
}
