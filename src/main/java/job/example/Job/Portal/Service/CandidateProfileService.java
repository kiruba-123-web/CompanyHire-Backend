package job.example.Job.Portal.Service;

import job.example.Job.Portal.DTO.CandidateProfileResponseDTO;
import job.example.Job.Portal.Entity.CandidateProfile;
import job.example.Job.Portal.Entity.User;
import job.example.Job.Portal.Repository.CandidateProfileRepo;
import job.example.Job.Portal.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateProfileService  {

    private final CandidateProfileRepo candidateProfileRepo;
    private final UserRepo userRepo;


    public String CreateProfile(Integer userId, CandidateProfile profile){
        User ExistingUser=userRepo.findById(userId).orElseThrow(()->new RuntimeException(" user Not found"));



        profile.setUser(ExistingUser);

        candidateProfileRepo.save(profile);

        return "succefully";
    }

    public CandidateProfile getProfileByUserId(Integer userId) {
        return candidateProfileRepo.findByUser_UserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidate profile not found"
                ));
    }
    public CandidateProfileResponseDTO convertToDTO(CandidateProfile profile) {
        CandidateProfileResponseDTO dto = new CandidateProfileResponseDTO();

        dto.setProfileId(profile.getProfileId());
        dto.setQualification(profile.getQualification());
        dto.setExperience(profile.getExperience());
        dto.setSkills(profile.getSkills());
        dto.setResumePath(profile.getResumePath());
        dto.setUserId(profile.getUser().getUserId());
        dto.setEmail(profile.getUser().getEmail());
        dto.setCreatedAt(profile.getCreatedAt());
        dto.setUpdatedAt(profile.getUpdatedAt());

        return dto;
    }
    public String updateProfile(Integer userId, CandidateProfile updatedProfile) {

        CandidateProfile existingProfile = (CandidateProfile) candidateProfileRepo.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Candidate profile not found"));

        existingProfile.setQualification(updatedProfile.getQualification());
        existingProfile.setExperience(updatedProfile.getExperience());
        existingProfile.setSkills(updatedProfile.getSkills());
        existingProfile.setResumePath(updatedProfile.getResumePath());

        candidateProfileRepo.save(existingProfile);

        return "Profile updated successfully";
    }

    public String deleteProfile(Integer userId) {

        CandidateProfile existingProfile = (CandidateProfile) candidateProfileRepo.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Candidate profile not found"));

        candidateProfileRepo.delete(existingProfile);

        return "Profile deleted successfully";
    }


    public String uploadResume(Integer userId, MultipartFile file) {

        try {
            // Find candidate profile
            CandidateProfile profile = candidateProfileRepo
                    .findByUser_UserId(userId)
                    .orElseThrow(() ->
                            new RuntimeException("Candidate profile not found"));

            // Check empty file
            if (file == null || file.isEmpty()) {
                throw new RuntimeException("Please select a resume file");
            }

            // Validate filename
            String originalFilename = file.getOriginalFilename();

            if (originalFilename == null) {
                throw new RuntimeException("Invalid file");
            }

            String extension = originalFilename.substring(
                    originalFilename.lastIndexOf(".") + 1
            ).toLowerCase();

            // Allow PDF and DOCX only
            if (!extension.equals("pdf") && !extension.equals("docx")) {
                throw new RuntimeException(
                        "Only PDF and DOCX files are allowed");
            }

            // Validate content type
            String contentType = file.getContentType();

            if (!"application/pdf".equalsIgnoreCase(contentType) &&
                    !"application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                            .equalsIgnoreCase(contentType)) {
                throw new RuntimeException("Invalid resume file format");
            }

            // Create upload directory
            Path uploadDirectory = Paths.get("uploads/resume");

            Files.createDirectories(uploadDirectory);

            // Generate unique filename
            String fileName = UUID.randomUUID() + "." + extension;

            // Save file
            Path filePath = uploadDirectory.resolve(fileName);

            Files.copy(
                    file.getInputStream(),
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Save path in database
            profile.setResumePath(filePath.toString());

            candidateProfileRepo.save(profile);

            return "Resume uploaded successfully";

        } catch (IOException e) {
            throw new RuntimeException("Unable to upload resume", e);
        }
    }

}
