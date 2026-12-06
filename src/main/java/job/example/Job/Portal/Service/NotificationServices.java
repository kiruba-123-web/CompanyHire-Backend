package job.example.Job.Portal.Service;


import job.example.Job.Portal.DTO.NotificationResponseDTO;
import job.example.Job.Portal.Entity.Application;
import job.example.Job.Portal.Entity.Notification;
import job.example.Job.Portal.Entity.NotificationType;
import job.example.Job.Portal.Entity.User;
import job.example.Job.Portal.Repository.ApplicationRepo;
import job.example.Job.Portal.Repository.NotificationRepo;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServices {

    private final NotificationRepo notificationRepo;
    private final UserRepo userRepo;
    private final ApplicationRepo applicationRepo;

    public String createNotification(Integer userId, Integer applicationId) {

        User existingUser = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Application existingApplication = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Notification notification = new Notification();

        notification.setMessage("Application decision deadline exceeded");
        notification.setNotificationType(NotificationType.OVERDUE);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);
        notification.setUser(existingUser);
        notification.setApplication(existingApplication);

        notificationRepo.save(notification);

        return "Notification created successfully";
    }

    public List<NotificationResponseDTO> getAllNotifications(Integer userId) {
        return notificationRepo.findByUser_UserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<NotificationResponseDTO> getUnreadNotifications(Integer userId) {
        return notificationRepo.findByUser_UserIdAndIsReadFalse(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public String markNotificationAsRead(Integer notificationId) {
        Notification notification = notificationRepo.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);
        notificationRepo.save(notification);

        return "Notification marked as read successfully";
    }

    private NotificationResponseDTO convertToDTO(Notification notification) {

        NotificationResponseDTO dto = new NotificationResponseDTO();

        dto.setNotificationId(notification.getNotificationId());
        dto.setMessage(notification.getMessage());
        dto.setNotificationType(notification.getNotificationType());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setRead(notification.isRead());
        dto.setApplicationId(notification.getApplication().getApplicationId());
        dto.setJobTitle(notification.getApplication().getJob().getTitle());

        return dto;
    }
}
