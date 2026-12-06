package job.example.Job.Portal.Repository;

import job.example.Job.Portal.Entity.EmploymentType;
import job.example.Job.Portal.Entity.Job;
import job.example.Job.Portal.Entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobRepo extends JpaRepository<Job,Integer> {


    List<Job> findByStatus(JobStatus jobStatus);

    List<Job> findByTitleContainingIgnoreCase(String title);

    List<Job> findByLocationContainingIgnoreCase(String location);

    List<Job> findByEmploymentType(EmploymentType employmentType);

    List<Job> findByExperienceRequiredContainingIgnoreCase(String experience);
    List<Job> findBySalaryMaxGreaterThanEqualAndSalaryMinLessThanEqual(
            BigDecimal minSalary, BigDecimal maxSalary);
    
    List<Job> findByStatusAndClosingDateBefore(JobStatus jobStatus, LocalDate currentDate);

    List<Job> findByPostedBy_UserId(Integer userId);

    List<Job> findBySalaryMinGreaterThanEqualAndSalaryMaxLessThanEqual(BigDecimal minSalary, BigDecimal maxSalary);
}
