package job.example.Job.Portal.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name="Application", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "job_id"})})
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer applicationId;

    private LocalDateTime appliedAt;

    private LocalDateTime decisionDeadline;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User candidate;


    @ManyToOne
    @JoinColumn(name="job_id")
    private Job job;


    @PrePersist
    public void onCreate() {
        appliedAt = LocalDateTime.now();

        if (status == null) {
            status = ApplicationStatus.APPLIED;
        }
    }
}
