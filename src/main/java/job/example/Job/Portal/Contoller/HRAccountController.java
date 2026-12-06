
package job.example.Job.Portal.Contoller;

import job.example.Job.Portal.Service.HRAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hr/account")
public class HRAccountController {

    private final HRAccountService hrAccountService;

    @PostMapping("/create")
    public ResponseEntity<String> createHRAccount() {

        String result = hrAccountService.createHRAccount();

        return ResponseEntity.ok(result);
    }
}
