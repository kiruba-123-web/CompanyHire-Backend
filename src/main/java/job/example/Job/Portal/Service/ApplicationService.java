
package job.example.Job.Portal.Service;

import job.example.Job.Portal.DTO.ApplicationDashboardDTO;
import job.example.Job.Portal.DTO.ApplicationResponseDTO;
import job.example.Job.Portal.DTO.JobApplicationStatsDTO;
import job.example.Job.Portal.Entity.*;
import job.example.Job.Portal.Repository.ApplicationRepo;
import job.example.Job.Portal.Repository.CandidateProfileRepo;
import job.example.Job.Portal.Repository.JobRepo;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepo applicationRepo;
    private final UserRepo userRepo;
    private final JobRepo jobRepo;
    private final CandidateProfileRepo candidateProfileRepo;
    private final ApplicationStatusHistoryService applicationStatusHistoryService;
    private final NotificationServices notificationService;

    // Candidate applies for a job
    public String applyForJob(String email, Integer jobId) {

        User candidate = userRepo.findByEmail(email).orElse(null);

        if (candidate == null) {
            return "User not found";
        }

        if (candidate.getRole() != Role.CANDIDATE) {
            return "Only candidates can apply for jobs";
        }

        Job job = jobRepo.findById(jobId).orElse(null);

        if (job == null) {
            return "Job not found";
        }

        if (job.getStatus() != JobStatus.OPEN ||
                job.getClosingDate() == null ||
                job.getClosingDate().isBefore(LocalDate.now())) {
            return "Job is not available for application";
        }

        boolean alreadyApplied =
                applicationRepo.existsByCandidate_UserIdAndJob_JobId(
                        candidate.getUserId(), jobId);

        if (alreadyApplied) {
            return "You have already applied for this job";
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setAppliedAt(LocalDateTime.now());
        application.setDecisionDeadline(
                calculateDecisionDeadline(application.getAppliedAt()));
        application.setStatus(ApplicationStatus.APPLIED);

        Application savedApplication = applicationRepo.save(application);

        applicationStatusHistoryService.saveInitialApplicationHistory(
                savedApplication.getApplicationId()
        );

        return "Application submitted successfully";
    }

    // Update application status
    @Transactional
    public String updateApplicationStatus(
            Integer applicationId,
            ApplicationStatus newStatus,
            String email) {

        User existingUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (existingUser.getRole() != Role.HR &&
                existingUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only HR or Admin can update application status");
        }

        Application existingApplication = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (existingUser.getRole() == Role.HR &&
                !existingApplication.getJob().getPostedBy().getUserId()
                        .equals(existingUser.getUserId())) {

            throw new AccessDeniedException(
                    "You can update applications only for jobs posted by you");
        }

        ApplicationStatus oldStatus = existingApplication.getStatus();

        if (!isValidStatusTransition(oldStatus, newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status transition: " + oldStatus + " to " + newStatus);
        }

        existingApplication.setStatus(newStatus);

        applicationRepo.save(existingApplication);

        applicationStatusHistoryService.saveStatusHistory(
                applicationId,
                oldStatus,
                newStatus,
                existingUser.getUserId()
        );

        return "Updated successfully";
    }

    // Calculate 3 working days, excluding Saturday and Sunday
    private LocalDateTime calculateDecisionDeadline(LocalDateTime appliedAt) {

        LocalDateTime deadline = appliedAt;
        int workingDays = 0;

        while (workingDays < 3) {

            deadline = deadline.plusDays(1);

            if (deadline.getDayOfWeek() != DayOfWeek.SATURDAY &&
                    deadline.getDayOfWeek() != DayOfWeek.SUNDAY) {

                workingDays++;
            }
        }

        return deadline;
    }

    // Automatically mark overdue applications


    @Transactional
    public String markOverdueApplications() {

        List<ApplicationStatus> statuses = List.of(
                ApplicationStatus.APPLIED,
                ApplicationStatus.UNDER_REVIEW
        );

        List<Application> overdueApplications =
                applicationRepo.findByDecisionDeadlineBeforeAndStatusIn(
                        LocalDateTime.now(), statuses);

        for (Application application : overdueApplications) {

            ApplicationStatus oldStatus = application.getStatus();

            application.setStatus(ApplicationStatus.OVERDUE);

            applicationRepo.save(application);

            applicationStatusHistoryService.saveSystemStatusHistory(
                    application.getApplicationId(),
                    oldStatus,
                    ApplicationStatus.OVERDUE
            );

            // Send notification to permanent HR account
            Integer userId = 13;

            Integer applicationId = application.getApplicationId();

            notificationService.createNotification(userId, applicationId);
        }

        return overdueApplications.size() +
                " applications marked as overdue";
    }


    // Convert application entity to response DTO
    private ApplicationResponseDTO convertToDTO(Application application) {

        ApplicationResponseDTO dto = new ApplicationResponseDTO();

        dto.setApplicationId(application.getApplicationId());
        dto.setStatus(application.getStatus());
        dto.setAppliedAt(application.getAppliedAt());
        dto.setDecisionDeadline(application.getDecisionDeadline());

        // Job details
        dto.setJobTitle(application.getJob().getTitle());
        dto.setJobLocation(application.getJob().getLocation());
        dto.setSalaryMin(application.getJob().getSalaryMin());
        dto.setSalaryMax(application.getJob().getSalaryMax());

        // Candidate details
        User candidate = application.getCandidate();

        dto.setCandidateId(candidate.getUserId());
        dto.setCandidateName(candidate.getName());
        dto.setCandidateEmail(candidate.getEmail());

        // Candidate profile details
        candidateProfileRepo.findByUser_UserId(candidate.getUserId())
                .ifPresent(profile -> {
                    dto.setQualification(profile.getQualification());
                    dto.setExperience(profile.getExperience());
                    dto.setSkills(profile.getSkills());
                    dto.setResumePath(profile.getResumePath());
                });

        return dto;
    }

    // Validate application status transitions
    private boolean isValidStatusTransition(
            ApplicationStatus currentStatus,
            ApplicationStatus newStatus) {

        if (newStatus == null) {
            return false;
        }

        return switch (currentStatus) {

            case APPLIED ->
                    newStatus == ApplicationStatus.UNDER_REVIEW ||
                            newStatus == ApplicationStatus.OVERDUE;

            case UNDER_REVIEW ->
                    newStatus == ApplicationStatus.SHORTLISTED ||
                            newStatus == ApplicationStatus.REJECTED ||
                            newStatus == ApplicationStatus.OVERDUE;

            case SHORTLISTED ->
                    newStatus == ApplicationStatus.SELECTED ||
                            newStatus == ApplicationStatus.REJECTED;

            case OVERDUE ->
                    newStatus == ApplicationStatus.UNDER_REVIEW;

            case SELECTED, REJECTED -> false;
        };
    }

    // Candidate views their own applications
    public List<ApplicationResponseDTO> getCandidateApplications(String email) {

        User candidate = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (candidate.getRole() != Role.CANDIDATE) {
            throw new AccessDeniedException(
                    "Only candidates can view their applications");
        }

        List<Application> applications =
                applicationRepo.findByCandidate_UserId(candidate.getUserId());

        return applications.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // HR views applications for their own jobs; Admin can view any job
    public List<ApplicationResponseDTO> getApplicationsByJobId(
            Integer jobId, String email) {

        User existingUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (existingUser.getRole() != Role.HR &&
                existingUser.getRole() != Role.ADMIN) {

            throw new AccessDeniedException(
                    "Only HR or Admin can view applications");
        }

        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (existingUser.getRole() == Role.HR &&
                !job.getPostedBy().getUserId()
                        .equals(existingUser.getUserId())) {

            throw new AccessDeniedException(
                    "You can view applications only for your own jobs");
        }

        List<Application> applications =
                applicationRepo.findByJob_JobId(jobId);

        return applications.stream()
                .map(this::convertToDTO)
                .toList();
    }



    public ApplicationDashboardDTO getHRDashboard(String email) {

        User hr = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (hr.getRole() != Role.HR && hr.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only HR or Admin can view the dashboard");
        }

        Integer userId = hr.getUserId();

        ApplicationDashboardDTO dto = new ApplicationDashboardDTO();

        dto.setTotalApplications(
                applicationRepo.countByJob_PostedBy_UserId(userId));

        dto.setApplied(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.APPLIED));

        dto.setUnderReview(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.UNDER_REVIEW));

        dto.setShortlisted(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.SHORTLISTED));

        dto.setSelected(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.SELECTED));

        dto.setRejected(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.REJECTED));

        dto.setOverdue(
                applicationRepo.countByJob_PostedBy_UserIdAndStatus(
                        userId, ApplicationStatus.OVERDUE));

        return dto;
    }


    public List<JobApplicationStatsDTO> getJobWiseApplicationStats(String email) {

        User hr = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (hr.getRole() != Role.HR) {
            throw new AccessDeniedException(
                    "Only HR can view job-wise statistics");
        }

        List<Object[]> results =
                applicationRepo.getJobWiseApplicationStats(hr.getUserId());

        Map<Integer, JobApplicationStatsDTO> statsMap =
                new LinkedHashMap<>();

        for (Object[] row : results) {

            Integer jobId = (Integer) row[0];
            String jobTitle = (String) row[1];
            ApplicationStatus status = (ApplicationStatus) row[2];
            Long count = (Long) row[3];

            JobApplicationStatsDTO dto = statsMap.computeIfAbsent(
                    jobId,
                    id -> {
                        JobApplicationStatsDTO newDTO =
                                new JobApplicationStatsDTO();

                        newDTO.setJobId(jobId);
                        newDTO.setJobTitle(jobTitle);
                        newDTO.setTotalApplications(0L);
                        newDTO.setApplied(0L);
                        newDTO.setUnderReview(0L);
                        newDTO.setShortlisted(0L);
                        newDTO.setSelected(0L);
                        newDTO.setRejected(0L);
                        newDTO.setOverdue(0L);

                        return newDTO;
                    }
            );

            dto.setTotalApplications(
                    dto.getTotalApplications() + count);

            switch (status) {
                case APPLIED -> dto.setApplied(count);
                case UNDER_REVIEW -> dto.setUnderReview(count);
                case SHORTLISTED -> dto.setShortlisted(count);
                case SELECTED -> dto.setSelected(count);
                case REJECTED -> dto.setRejected(count);
                case OVERDUE -> dto.setOverdue(count);
            }
        }

        return List.copyOf(statsMap.values());
    }


    public List<ApplicationResponseDTO> getAllHRApplications(String email) {

        User hr = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (hr.getRole() != Role.HR &&
                hr.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only HR or Admin can view applications");
        }

        List<Application> applications =
                applicationRepo.findByJob_PostedBy_UserId(hr.getUserId());

        return applications.stream()
                .map(this::convertToDTO)
                .toList();
    }

}
