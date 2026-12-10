package di;

import com.google.inject.AbstractModule;
import notifiers.Notifiers;
import notifiers.TimeNotifierDecorator;

public class BankModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(Notifiers.class).to(TimeNotifierDecorator.class);
    }
}
