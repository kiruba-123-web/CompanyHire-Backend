package job.example.Job.Portal.Exception;

import jakarta.servlet.http.HttpServletRequest;
import job.example.Job.Portal.DTO.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        ErrorResponseDTO error = new ErrorResponseDTO();

        error.setTimestamp(LocalDateTime.now());
        error.setStatus(400);
        error.setError("Bad Request");
        error.setMessage(ex.getMessage());
        error.setPath(request.getRequestURI());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        ErrorResponseDTO error = new ErrorResponseDTO();

        error.setTimestamp(LocalDateTime.now());
        error.setStatus(400);
        error.setError("Bad Request");
        error.setMessage(ex.getBindingResult()
                .getFieldError().getDefaultMessage());
        error.setPath(request.getRequestURI());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponseDTO> handleResponseStatus(
            ResponseStatusException ex,
            HttpServletRequest request) {

        ErrorResponseDTO error = new ErrorResponseDTO();

        error.setTimestamp(LocalDateTime.now());
        error.setStatus(ex.getStatusCode().value());
        error.setError(ex.getStatusCode().toString());
        error.setMessage(ex.getReason());
        error.setPath(request.getRequestURI());

        return ResponseEntity.status(ex.getStatusCode()).body(error);
    }
}
