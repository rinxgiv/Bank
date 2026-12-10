package notifiers;

import com.google.inject.Singleton;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Singleton
public class TimeNotifierDecorator extends NotifierDecorator {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss:SSS");

    public void notify(String message) {
        super.notify(message + " " + LocalTime.now().format(TIME_FORMAT));
    }
}
