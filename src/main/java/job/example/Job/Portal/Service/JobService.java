package job.example.Job.Portal.Service;

import job.example.Job.Portal.DTO.JobResponseDTO;
import job.example.Job.Portal.Entity.*;
import job.example.Job.Portal.Repository.JobRepo;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepo jobRepo;
    private final UserRepo userRepo;

    public String addJob(Integer userId, Job job) {

        User existingUser = userRepo.findById(userId).orElse(null);

        if (existingUser == null) {
            return "HR user not found";
        }

        if (existingUser.getRole() != Role.HR &&
                existingUser.getRole() != Role.ADMIN) {
            return "Only HR or Admin can post jobs";
        }

        job.setPostedBy(existingUser);
        job.setStatus(JobStatus.OPEN);

        jobRepo.save(job);

        return "Job added successfully";
    }


    public List<Job> getAllJob(){
        return jobRepo.findAll();
    }

    public Job getJobById(Integer jobId) {
        return jobRepo.findById(jobId).orElse(null);
    }

    public String updateJob(Integer jobId, Integer userId, Job updatedJob) {

        Job existingJob = jobRepo.findById(jobId).orElse(null);

        if (existingJob == null) {
            return "Job not found";
        }

        User existingUser = userRepo.findById(userId).orElse(null);

        if (existingUser == null) {
            return "User not found";
        }

        if (existingUser.getRole() != Role.HR &&
                existingUser.getRole() != Role.ADMIN) {
            return "Only HR or Admin can update jobs";
        }

        if (existingUser.getRole() == Role.HR &&
                !existingJob.getPostedBy().getUserId().equals(userId)) {
            return "You can update only your own jobs";
        }

        existingJob.setTitle(updatedJob.getTitle());
        existingJob.setDescription(updatedJob.getDescription());
        existingJob.setLocation(updatedJob.getLocation());
        existingJob.setEmploymentType(updatedJob.getEmploymentType());
        existingJob.setExperienceRequired(updatedJob.getExperienceRequired());
        existingJob.setSalaryMin(updatedJob.getSalaryMin());
        existingJob.setSalaryMax(updatedJob.getSalaryMax());
        existingJob.setSkillsRequired(updatedJob.getSkillsRequired());
        existingJob.setOpenings(updatedJob.getOpenings());
        existingJob.setClosingDate(updatedJob.getClosingDate());

        jobRepo.save(existingJob);

        return "Job updated successfully";
    }

    // Delete Job
    public String deleteJob(Integer jobId, Integer userId) {

        Job existingJob = jobRepo.findById(jobId).orElse(null);

        if (existingJob == null) {
            return "Job not found";
        }

        User existingUser = userRepo.findById(userId).orElse(null);

        if (existingUser == null) {
            return "User not found";
        }

        if (existingUser.getRole() != Role.HR &&
                existingUser.getRole() != Role.ADMIN) {
            return "Only HR or Admin can delete jobs";
        }

        if (existingUser.getRole() == Role.HR &&
                !existingJob.getPostedBy().getUserId().equals(userId)) {
            return "You can delete only your own jobs";
        }

        jobRepo.delete(existingJob);

        return "Job deleted successfully";
    }

    public List<Job> getOpenJobs() {
        return jobRepo.findByStatus(JobStatus.OPEN);
    }

    public List<Job> searchJobsByTitle(String title) {
        return jobRepo.findByTitleContainingIgnoreCase(title);
    }

    public List<Job> searchJobsByLocation(String location) {
        return jobRepo.findByLocationContainingIgnoreCase(location);
    }

    public List<Job> getJobsByEmploymentType(EmploymentType employmentType) {
        return jobRepo.findByEmploymentType(employmentType);
    }

    public List<Job> getJobsByExperience(String experience) {
        return jobRepo.findByExperienceRequiredContainingIgnoreCase(experience);
    }


    public List<Job> getJobsBySalaryRange(
            BigDecimal minSalary,
            BigDecimal maxSalary) {

        return jobRepo
                .findBySalaryMinGreaterThanEqualAndSalaryMaxLessThanEqual(
                        minSalary, maxSalary);
    }

    public List<Job> getJobsByStatus(JobStatus status) {
        return jobRepo.findByStatus(status);
    }

    public String closeExpiredJobs() {

        List<Job> expiredJobs = jobRepo.findByStatusAndClosingDateBefore(
                JobStatus.OPEN,
                LocalDate.now()
        );

        for (Job job : expiredJobs) {
            job.setStatus(JobStatus.CLOSED);
        }

        jobRepo.saveAll(expiredJobs);

        return expiredJobs.size() + " expired jobs closed successfully";
    }
    public List<Job> getJobsByHR(Integer userId) {
        return jobRepo.findByPostedBy_UserId(userId);
    }

    public boolean isJobAvailable(Integer jobId) {

        Job job = jobRepo.findById(jobId).orElse(null);

        if (job == null) {
            return false;
        }

        if (job.getStatus() != JobStatus.OPEN) {
            return false;
        }

        if (job.getClosingDate().isBefore(LocalDate.now())) {
            return false;
        }

        return true;
    }

    public JobResponseDTO convertToDTO(Job job) {

        JobResponseDTO dto = new JobResponseDTO();

        dto.setJobId(job.getJobId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setLocation(job.getLocation());
        dto.setEmploymentType(job.getEmploymentType());
        dto.setStatus(job.getStatus());
        dto.setExperienceRequired(job.getExperienceRequired());
        dto.setSalaryMin(job.getSalaryMin());
        dto.setSalaryMax(job.getSalaryMax());
        dto.setSkillsRequired(job.getSkillsRequired());
        dto.setOpenings(job.getOpenings());
        dto.setClosingDate(job.getClosingDate());
        dto.setCreatedAt(job.getCreatedAt());
        dto.setUpdatedAt(job.getUpdatedAt());
        dto.setPostedByUserId(job.getPostedBy().getUserId());

        return dto;
    }

    public List<JobResponseDTO> convertToDTOList(List<Job> jobs) {
        return jobs.stream()
                .map(this::convertToDTO)
                .toList();
    }


    public Integer getLoggedInUserId() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getUserId();
    }

}
