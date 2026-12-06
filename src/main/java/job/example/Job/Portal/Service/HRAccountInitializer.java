
package job.example.Job.Portal.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HRAccountInitializer implements CommandLineRunner {

    private final HRAccountService hrAccountService;

    @Override
    public void run(String... args) {
        String result = hrAccountService.createHRAccount();
        System.out.println("HR ACCOUNT SETUP: " + result);
    }
}

