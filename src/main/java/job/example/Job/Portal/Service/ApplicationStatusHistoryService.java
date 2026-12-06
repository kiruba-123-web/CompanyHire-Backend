
package job.example.Job.Portal.Service;

import job.example.Job.Portal.DTO.ApplicationStatusHistoryResponseDTO;
import job.example.Job.Portal.Entity.*;
import job.example.Job.Portal.Repository.ApplicationRepo;
import job.example.Job.Portal.Repository.ApplicationStatusHistoryRepo;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationStatusHistoryService {

    private final ApplicationStatusHistoryRepo applicationStatusHistoryRepo;
    private final ApplicationRepo applicationRepo;
    private final UserRepo userRepo;

    // Save status change made by HR or Admin
    public String saveStatusHistory(
            Integer applicationId,
            ApplicationStatus oldStatus,
            ApplicationStatus newStatus,
            Integer userId) {

        Application existingApplication = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User existingUser = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setApplication(existingApplication);
        history.setChangedBy(existingUser);
        history.setChangedAt(LocalDateTime.now());

        applicationStatusHistoryRepo.save(history);

        return "Status history added successfully";
    }

    // Save status change made automatically by the system
    public void saveSystemStatusHistory(
            Integer applicationId,
            ApplicationStatus oldStatus,
            ApplicationStatus newStatus) {

        Application existingApplication = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setApplication(existingApplication);
        history.setChangedBy(null);
        history.setChangedAt(LocalDateTime.now());

        applicationStatusHistoryRepo.save(history);
    }

    // Get application status timeline with access control
    public List<ApplicationStatusHistoryResponseDTO> getHistoryByApplicationId(
            Integer applicationId,
            String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Application application = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (user.getRole() == Role.CANDIDATE &&
                !application.getCandidate().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException(
                    "You can view only your own application history");
        }

        if (user.getRole() == Role.HR &&
                !application.getJob().getPostedBy().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException(
                    "You can view history only for your own jobs");
        }

        if (user.getRole() != Role.CANDIDATE &&
                user.getRole() != Role.HR &&
                user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access denied");
        }

        return applicationStatusHistoryRepo.
        findByApplication_ApplicationIdOrderByChangedAtAsc(applicationId)
                .stream()
                .map(history -> {
                    ApplicationStatusHistoryResponseDTO dto =
                            new ApplicationStatusHistoryResponseDTO();

                    dto.setHistoryId(history.getHistoryId());
                    dto.setApplicationId(applicationId);
                    dto.setOldStatus(history.getOldStatus());
                    dto.setNewStatus(history.getNewStatus());
                    dto.setChangedAt(history.getChangedAt());

                    dto.setChangedByName(
                            history.getChangedBy() == null
                                    ? "System"
                                    : history.getChangedBy().getName()
                    );

                    return dto;
                })
                .toList();
    }


    public void saveInitialApplicationHistory(Integer applicationId) {

        System.out.println("INITIAL HISTORY METHOD CALLED: " + applicationId);
        Application existingApplication = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        ApplicationStatusHistory history = new ApplicationStatusHistory();

        history.setOldStatus(null);
        history.setNewStatus(ApplicationStatus.APPLIED);
        history.setApplication(existingApplication);
        history.setChangedBy(existingApplication.getCandidate());
        history.setChangedAt(existingApplication.getAppliedAt());

        applicationStatusHistoryRepo.save(history);
    }

}
