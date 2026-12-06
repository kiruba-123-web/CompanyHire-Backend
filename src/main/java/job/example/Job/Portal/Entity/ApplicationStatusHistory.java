package job.example.Job.Portal.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name="ApplicationHistory")
public class ApplicationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer historyId;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus oldStatus;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus newStatus;

    private LocalDateTime changedAt;

    @ManyToOne
    @JoinColumn(name="application_id")
    private Application application;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User changedBy;
}
