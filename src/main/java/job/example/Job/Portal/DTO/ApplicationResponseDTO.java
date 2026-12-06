
package job.example.Job.Portal.DTO;

import job.example.Job.Portal.Entity.ApplicationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ApplicationResponseDTO {

    private Integer applicationId;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime decisionDeadline;

    // Job details
    private String jobTitle;
    private String jobLocation;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;

    // Candidate details
    private Integer candidateId;
    private String candidateName;
    private String candidateEmail;
    private String qualification;
    private String experience;
    private String skills;
    private String resumePath;
}
