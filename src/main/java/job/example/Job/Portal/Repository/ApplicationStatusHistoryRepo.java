
package job.example.Job.Portal.Repository;

import job.example.Job.Portal.Entity.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ApplicationStatusHistoryRepo
        extends JpaRepository<ApplicationStatusHistory, Integer> {

    // Get status history from oldest to newest
    List<ApplicationStatusHistory>
    findByApplication_ApplicationIdOrderByChangedAtAsc(Integer applicationId);

    Collection<Object> findByApplication_ApplicationId(Integer applicationId);
}
