
package job.example.Job.Portal.Repository;

import job.example.Job.Portal.Entity.CandidateProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateProfileRepo
        extends JpaRepository<CandidateProfile, Integer> {

    Optional<CandidateProfile> findByUser_UserId(Integer userId);
}
