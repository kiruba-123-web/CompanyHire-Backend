
package job.example.Job.Portal.Contoller;

import job.example.Job.Portal.DTO.ApplicationResponseDTO;
import job.example.Job.Portal.Entity.ApplicationStatus;
import job.example.Job.Portal.Service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/application")
public class ApplicationController {

    private final ApplicationService applicationService;

    // Candidate applies for a job
    @PostMapping("/apply/{jobId}")
    public ResponseEntity<String> applyForJob(
            @PathVariable Integer jobId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.applyForJob(
                        authentication.getName(), jobId));
    }

    // Candidate views their applications
    @GetMapping("/candidate")
    public ResponseEntity<List<ApplicationResponseDTO>> getCandidateApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getCandidateApplications(
                        authentication.getName()));
    }

    // HR views applications for a job
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationResponseDTO>> getApplicationsByJobId(
            @PathVariable Integer jobId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByJobId(
                        jobId, authentication.getName()));
    }

    // HR updates application status
    @PutMapping("/updateStatus/{applicationId}")
    public ResponseEntity<String> updateApplicationStatus(
            @PathVariable Integer applicationId,
            @RequestParam ApplicationStatus newStatus,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        applicationId, newStatus, authentication.getName()));
    }



    @GetMapping("/hr/all")
    public ResponseEntity<List<ApplicationResponseDTO>> getAllHRApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getAllHRApplications(
                        authentication.getName()));
    }

}
