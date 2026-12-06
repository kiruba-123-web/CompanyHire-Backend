package job.example.Job.Portal.Repository;

import job.example.Job.Portal.Entity.Application;
import job.example.Job.Portal.Entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApplicationRepo extends JpaRepository<Application,Integer> {
    boolean existsByCandidate_UserIdAndJob_JobId(Integer userId, Integer jobId);

    List<Application> findByCandidate_UserId(Integer jobId);


    long countByJob_PostedBy_UserId(Integer userId);

    long countByJob_PostedBy_UserIdAndStatus(
            Integer userId,
            ApplicationStatus status
    );



    @Query("""
    SELECT a.job.jobId, a.job.title, a.status, COUNT(a)
    FROM Application a
    WHERE a.job.postedBy.userId = :userId
    GROUP BY a.job.jobId, a.job.title, a.status
""")
    List<Object[]> getJobWiseApplicationStats(@Param("userId") Integer userId);

    List<Application> findByJob_JobId(Integer jobId);

    List<Application> findByDecisionDeadlineBeforeAndStatusIn(LocalDateTime now, List<ApplicationStatus> statuses);

    List<Application> findByJob_PostedBy_UserId(Integer userId);
}
