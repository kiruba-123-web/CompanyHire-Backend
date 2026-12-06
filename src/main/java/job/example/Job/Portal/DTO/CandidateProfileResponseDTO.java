package job.example.Job.Portal.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CandidateProfileResponseDTO {

    private Integer profileId;
    private String qualification;
    private String experience;
    private String skills;
    private String resumePath;
    private Integer userId;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
