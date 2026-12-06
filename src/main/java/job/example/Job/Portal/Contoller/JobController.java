package job.example.Job.Portal.Contoller;

import jakarta.validation.Valid;
import job.example.Job.Portal.DTO.JobResponseDTO;
import job.example.Job.Portal.Entity.EmploymentType;
import job.example.Job.Portal.Entity.Job;

import job.example.Job.Portal.Entity.JobStatus;
import job.example.Job.Portal.Service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value="job")
public class JobController {

    private final JobService jobService;

    @PostMapping("/addjobs")
    public ResponseEntity<String> addJobs(@Valid @RequestBody Job job) {

        Integer userId = jobService.getLoggedInUserId();

        String result = jobService.addJob(userId, job);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/all")
    public ResponseEntity<List<JobResponseDTO>> getAllJobs() {

        List<JobResponseDTO> jobs = jobService.getAllJob()
                .stream()
                .map(jobService::convertToDTO)
                .toList();

        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponseDTO> getJobById(
            @PathVariable Integer jobId) {

        Job job = jobService.getJobById(jobId);

        if (job == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(jobService.convertToDTO(job));
    }


    @PutMapping("/update/{jobId}")
    public ResponseEntity<String> updateJob(
            @PathVariable Integer jobId,
            @Valid @RequestBody Job job) {

        Integer userId = jobService.getLoggedInUserId();

        String result = jobService.updateJob(jobId, userId, job);

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/delete/{jobId}")
    public ResponseEntity<String> deleteJob(
            @PathVariable Integer jobId) {

        Integer userId = jobService.getLoggedInUserId();

        String result = jobService.deleteJob(jobId, userId);

        return ResponseEntity.ok(result);
    }



    @GetMapping("/open")
    public ResponseEntity<List<JobResponseDTO>> getOpenJobs() {

        List<JobResponseDTO> jobs = jobService.getOpenJobs()
                .stream()
                .map(jobService::convertToDTO)
                .toList();

        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/search/location")
    public ResponseEntity<List<Job>> searchJobsByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(
                jobService.searchJobsByLocation(location)
        );
    }

    @GetMapping("/filter/type")
    public ResponseEntity<List<Job>> getJobsByEmploymentType(
            @RequestParam EmploymentType employmentType) {

        return ResponseEntity.ok(
                jobService.getJobsByEmploymentType(employmentType)
        );
    }

    @GetMapping("/filter/experience")
    public ResponseEntity<List<Job>> getJobsByExperience(
            @RequestParam String experience) {

        return ResponseEntity.ok(
                jobService.getJobsByExperience(experience)
        );
    }

    @GetMapping("/filter/salary")
    public ResponseEntity<List<Job>> getJobsBySalaryRange(
            @RequestParam BigDecimal minSalary,
            @RequestParam BigDecimal maxSalary) {

        return ResponseEntity.ok(
                jobService.getJobsBySalaryRange(minSalary, maxSalary)
        );
    }

    @GetMapping("/filter/status")
    public ResponseEntity<List<Job>> getJobsByStatus(
            @RequestParam JobStatus status) {

        return ResponseEntity.ok(
                jobService.getJobsByStatus(status)
        );
    }

    @PutMapping("/close-expired")
    public ResponseEntity<String> closeExpiredJobs() {
        return ResponseEntity.ok(jobService.closeExpiredJobs());
    }

    @GetMapping("/hr/{userId}")
    public ResponseEntity<List<Job>> getJobsByHR(
            @PathVariable Integer userId) {

        return ResponseEntity.ok(jobService.getJobsByHR(userId));
    }


    @GetMapping("/availability/{jobId}")
    public ResponseEntity<String> checkJobAvailability(
            @PathVariable Integer jobId) {

        boolean available = jobService.isJobAvailable(jobId);

        if (available) {
            return ResponseEntity.ok("Job is available for application");
        }

        return ResponseEntity.badRequest()
                .body("Job is not available for application");
    }



    @GetMapping("/search")
    public ResponseEntity<List<JobResponseDTO>> searchJobs(
            @RequestParam String title) {

        return ResponseEntity.ok(
                jobService.convertToDTOList(
                        jobService.searchJobsByTitle(title)
                )
        );
    }
    }

