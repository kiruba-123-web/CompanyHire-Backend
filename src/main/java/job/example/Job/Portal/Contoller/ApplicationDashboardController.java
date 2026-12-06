
package job.example.Job.Portal.Contoller;

import job.example.Job.Portal.DTO.ApplicationDashboardDTO;
import job.example.Job.Portal.Service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/applicationDashboard")
public class ApplicationDashboardController {

    private final ApplicationService applicationService;

    @GetMapping("/hr")
    public ResponseEntity<ApplicationDashboardDTO> getHRDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getHRDashboard(
                        authentication.getName()
                )
        );
    }
}

