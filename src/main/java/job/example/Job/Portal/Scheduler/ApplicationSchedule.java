package job.example.Job.Portal.Scheduler;

import job.example.Job.Portal.Service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component

public class ApplicationSchedule {
    private final ApplicationService applicationService;

    @Scheduled(cron = "0 * * * * *")
    public void checkOverdueApplications() {
        System.out.println("Application scheduler executed");
        applicationService.markOverdueApplications();
    }
}
