
package job.example.Job.Portal.DTO;

import lombok.Data;

@Data
public class JobApplicationStatsDTO {

    private Integer jobId;

    private String jobTitle;

    private Long totalApplications;

    private Long applied;

    private Long underReview;

    private Long shortlisted;

    private Long selected;

    private Long rejected;

    private Long overdue;
}
