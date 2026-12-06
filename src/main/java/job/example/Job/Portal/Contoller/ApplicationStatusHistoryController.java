
package job.example.Job.Portal.Contoller;

import job.example.Job.Portal.DTO.ApplicationStatusHistoryResponseDTO;
import job.example.Job.Portal.Service.ApplicationStatusHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/applicationHistory")
public class ApplicationStatusHistoryController {

    private final ApplicationStatusHistoryService applicationStatusHistoryService;

    // View application status history
    @GetMapping("/{applicationId}")
    public ResponseEntity<List<ApplicationStatusHistoryResponseDTO>>
    getHistoryByApplicationId(
            @PathVariable Integer applicationId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationStatusHistoryService.getHistoryByApplicationId(
                        applicationId,
                        authentication.getName()
                )
        );
    }
}
