
package job.example.Job.Portal.Contoller;

import job.example.Job.Portal.DTO.JobApplicationStatsDTO;
import job.example.Job.Portal.Service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/applicationStats")
public class JobApplicationStatsController {

    private final ApplicationService applicationService;

    @GetMapping("/job-wise")
    public ResponseEntity<List<JobApplicationStatsDTO>>
    getJobWiseApplicationStats(Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getJobWiseApplicationStats(
                        authentication.getName()
                )
        );
    }
}
