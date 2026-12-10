package notifiers;

import com.google.inject.Inject;

public abstract class NotifierDecorator implements Notifiers {

    @Inject
    protected ConsoleNotifier wrapped;

    public void notify(String message) {
        wrapped.notify(message);
    }
}
