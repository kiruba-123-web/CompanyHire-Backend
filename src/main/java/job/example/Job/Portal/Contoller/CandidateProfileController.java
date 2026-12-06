package job.example.Job.Portal.Contoller;

import org.springframework.core.io.Resource;
import job.example.Job.Portal.DTO.CandidateProfileResponseDTO;
import job.example.Job.Portal.Entity.CandidateProfile;
import job.example.Job.Portal.Service.CandidateProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "candidateProfile")
public class CandidateProfileController {

    private final CandidateProfileService candidateProfileService;

    @PostMapping(value = "/{userId}")
    public ResponseEntity<String> CreateProfile(
            @PathVariable Integer userId,
            @RequestBody CandidateProfile profile) {

        String result = candidateProfileService.CreateProfile(userId, profile);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/getProfile/{userId}")
    public ResponseEntity<CandidateProfileResponseDTO> getProfile(
            @PathVariable Integer userId) {

        CandidateProfile profile =
                candidateProfileService.getProfileByUserId(userId);

        return ResponseEntity.ok(
                candidateProfileService.convertToDTO(profile));
    }

    @PutMapping("/updateProfile/{userId}")
    public ResponseEntity<String> updateProfile(
            @PathVariable Integer userId,
            @RequestBody CandidateProfile profile) {

        String result = candidateProfileService.updateProfile(userId, profile);
        return ResponseEntity.ok(result);
    }

    @PostMapping(
            value = "/uploadResume/{userId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadResume(
            @PathVariable Integer userId,
            @RequestParam("file") MultipartFile file) {

        String result = candidateProfileService.uploadResume(userId, file);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/deleteProfile/{userId}")
    public ResponseEntity<String> deleteProfile(
            @PathVariable Integer userId) {

        String result = candidateProfileService.deleteProfile(userId);
        return ResponseEntity.ok(result);
    }





    @GetMapping("/viewResume/{userId}")
    public ResponseEntity<Resource> viewResume(
            @PathVariable Integer userId) throws IOException {

        CandidateProfile profile =
                candidateProfileService.getProfileByUserId(userId);

        if (profile.getResumePath() == null ||
                profile.getResumePath().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Path uploadDirectory = Paths.get("uploads", "resume")
                .toAbsolutePath()
                .normalize();

        String storedPath = profile.getResumePath()
                .replace("\\", "/");

        Path filePath = Paths.get(storedPath)
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(uploadDirectory) ||
                !Files.exists(filePath) ||
                !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String fileName = filePath.getFileName().toString();
        String extension = fileName.substring(
                fileName.lastIndexOf(".") + 1
        ).toLowerCase();

        String contentType;

        switch (extension) {
            case "pdf":
                contentType = "application/pdf";
                break;

            case "doc":
                contentType = "application/msword";
                break;

            case "docx":
                contentType =
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                break;

            default:
                return ResponseEntity.badRequest().build();
        }

        Resource resource =
                new InputStreamResource(Files.newInputStream(filePath));

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\""
                )
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }


}