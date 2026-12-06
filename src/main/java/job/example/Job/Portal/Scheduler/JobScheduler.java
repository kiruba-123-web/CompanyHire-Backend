package job.example.Job.Portal.Scheduler;

import job.example.Job.Portal.Service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobScheduler {

    private final JobService jobService;

    @Scheduled(cron = "0 0 * * * *")
    public void checkExpiredJobs() {
        jobService.closeExpiredJobs();
    }
}