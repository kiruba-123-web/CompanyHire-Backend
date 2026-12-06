package job.example.Job.Portal.DTO;

import job.example.Job.Portal.Entity.EmploymentType;
import job.example.Job.Portal.Entity.JobStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
public class JobResponseDTO {

    private Integer jobId;
    private String title;
    private String description;
    private String location;
    private EmploymentType employmentType;
    private JobStatus status;
    private String experienceRequired;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String skillsRequired;
    private Integer openings;
    private LocalDate closingDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer postedByUserId;
}
