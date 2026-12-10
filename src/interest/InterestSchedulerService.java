package interest;

import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.time.Duration;

@Singleton
public class InterestSchedulerService {

    private static final Duration INTEREST_INTERVAL = Duration.ofMinutes(1);

    @Inject
    private InterestService interestService;

    private final Scheduler scheduler = new Scheduler();

    public void start() {
        scheduler.schedule(
                "Úročení spořicích účtů",
                interestService::applyInterest,
                Schedules.afterInitialDelay(Schedules.fixedDelaySchedule(INTEREST_INTERVAL), Duration.ZERO)
        );
    }

    public void stop() {
        scheduler.gracefullyShutdown();
    }
}
