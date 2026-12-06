
package job.example.Job.Portal.Service;

import job.example.Job.Portal.Entity.User;
import job.example.Job.Portal.Entity.Role;
import job.example.Job.Portal.Entity.AccountStatus;
import job.example.Job.Portal.Repository.UserRepo;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HRAccountService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${companyhire.hr.name}")
    private String hrName;

    @Value("${companyhire.hr.email}")
    private String hrEmail;

    @Value("${companyhire.hr.password}")
    private String hrPassword;

    @Value("${companyhire.hr.phone}")
    private String hrPhone;

    public String createHRAccount() {

        if (userRepo.existsByEmail(hrEmail)) {
            return "HR account already exists";
        }

        User user = new User();

        user.setName(hrName);
        user.setEmail(hrEmail);
        user.setPhone(hrPhone);
        user.setPassword(passwordEncoder.encode(hrPassword));
        user.setRole(Role.HR);
        user.setAccountStatus(AccountStatus.ACTIVE);

        userRepo.save(user);

        return "HR account created successfully";
    }
}
