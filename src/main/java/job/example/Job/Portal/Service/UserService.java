package job.example.Job.Portal.Service;


import jakarta.validation.Valid;
import job.example.Job.Portal.DTO.AuthResponse;
import job.example.Job.Portal.DTO.LoginRequestDTO;
import job.example.Job.Portal.Entity.AccountStatus;
import job.example.Job.Portal.Entity.Role;
import job.example.Job.Portal.Entity.User;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private JwtService jwtService;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public String Register( User user){
        User ExistingUser = (User) userRepo.findByEmail(user.getEmail()).orElse(null);

        if(ExistingUser!=null){
            return "Already Register";
        }


        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.setRole(Role.CANDIDATE);

        user.setAccountStatus(AccountStatus.ACTIVE);

        userRepo.save(user);
        return "Register Succefully";
    }




    public AuthResponse Login(@Valid LoginRequestDTO user) {

        User existingUser = userRepo.findByEmail(user.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Please Register First"));

        if (existingUser.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Account is Inactive");
        }

        if (!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid Password");
        }

        String token = jwtService.generateToken(existingUser.getEmail());

        AuthResponse response = new AuthResponse();
        response.setUserId(existingUser.getUserId());
        response.setEmail(existingUser.getEmail());
        response.setRole(existingUser.getRole());
        response.setToken(token);

        return response;
    }
}
