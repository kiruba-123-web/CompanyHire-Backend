package job.example.Job.Portal.Contoller;

import jakarta.validation.Valid;
import job.example.Job.Portal.DTO.AuthResponse;
import job.example.Job.Portal.DTO.LoginRequestDTO;
import job.example.Job.Portal.Entity.User;
import job.example.Job.Portal.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value="user")
public class UserController {

    private final UserService userService;

    @PostMapping(value="newregister")
    public ResponseEntity<String> register(  @Valid @RequestBody User user){
        String result=userService.Register(user);
        return  ResponseEntity.ok(result);

    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> Login(
            @Valid @RequestBody LoginRequestDTO user) {
        return ResponseEntity.ok(userService.Login(user));
    }


}
