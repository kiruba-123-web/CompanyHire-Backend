package job.example.Job.Portal.DTO;

import job.example.Job.Portal.Entity.Role;
import lombok.Data;

@Data
public class AuthResponse {

    private Integer userId;
    private String email;
    private Role role;
    private String token;
}
