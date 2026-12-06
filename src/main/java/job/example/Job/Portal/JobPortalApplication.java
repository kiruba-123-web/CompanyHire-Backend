
package job.example.Job.Portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@SpringBootApplication
@EnableScheduling
public class JobPortalApplication {

	public static void main(String[] args) {

		System.out.println("DB URL: " + System.getenv("DB_URL"));
		System.out.println("DB USERNAME: " + System.getenv("DB_USERNAME"));
		System.out.println("DB PASSWORD PRESENT: " +
				(System.getenv("DB_PASSWORD") != null &&
						!System.getenv("DB_PASSWORD").isBlank()));

		// Direct TiDB connection test
		try (Connection con = DriverManager.getConnection(
				System.getenv("DB_URL"),
				System.getenv("DB_USERNAME"),
				System.getenv("DB_PASSWORD"))) {

			System.out.println("TIDB CONNECTION SUCCESSFUL");

		} catch (SQLException e) {
			System.out.println("TIDB CONNECTION FAILED");
			e.printStackTrace();
		}

		SpringApplication.run(JobPortalApplication.class, args);
	}
}
