
package job.example.Job.Portal.DTO;

import job.example.Job.Portal.Entity.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationStatusHistoryResponseDTO {

    private Integer historyId;
    private Integer applicationId;
    private ApplicationStatus oldStatus;
    private ApplicationStatus newStatus;
    private LocalDateTime changedAt;
    private String changedByName;
}
