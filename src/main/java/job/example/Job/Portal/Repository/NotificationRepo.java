package job.example.Job.Portal.Repository;

import job.example.Job.Portal.Entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo extends JpaRepository<Notification,Integer> {
    List<Notification> findByUser_UserId(Integer userId);

    List<Notification> findByUser_UserIdAndIsReadFalse(Integer userId);
}
