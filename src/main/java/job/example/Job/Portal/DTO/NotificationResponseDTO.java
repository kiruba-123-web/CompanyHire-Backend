package job.example.Job.Portal.DTO;



import job.example.Job.Portal.Entity.NotificationType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationResponseDTO {

    private Integer notificationId;
    private String message;
    private NotificationType notificationType;
    private LocalDateTime createdAt;
    private boolean read;
    private Integer applicationId;
    private String jobTitle;
}
