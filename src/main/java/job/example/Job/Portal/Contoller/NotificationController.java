package job.example.Job.Portal.Contoller;


import job.example.Job.Portal.DTO.NotificationResponseDTO;
import job.example.Job.Portal.Entity.Notification;
import job.example.Job.Portal.Service.NotificationServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationServices notificationService;

    @GetMapping("/all/{userId}")
    public ResponseEntity<List<NotificationResponseDTO>> getAllNotifications(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(
                notificationService.getAllNotifications(userId));
    }

    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadNotifications(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(userId));
    }

    @PutMapping("/read/{notificationId}")
    public ResponseEntity<String> markNotificationAsRead(
            @PathVariable Integer notificationId) {
        return ResponseEntity.ok(
                notificationService.markNotificationAsRead(notificationId));
    }
}
