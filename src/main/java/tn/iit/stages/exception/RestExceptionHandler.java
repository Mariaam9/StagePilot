package tn.iit.stages.exception;


import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(basePackages = "tn.iit.stages.rest")
public class RestExceptionHandler {
    @ExceptionHandler({StageIntrouvableException.class, EntiteIntrouvableException.class})
    public ResponseEntity<Map<String, String>> introuvable(RuntimeException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({AffectationInvalideException.class, RegleMetierException.class})
    public ResponseEntity<Map<String, String>> conflit(RuntimeException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> refuse(AccessDeniedException e) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError() == null ? "Données invalides."
                : e.getBindingResult().getFieldError().getField() + " : " + e.getBindingResult().getFieldError().getDefaultMessage();
        return reponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> formatInvalide(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Format de données invalide.");
    }

    private ResponseEntity<Map<String, String>> reponse(HttpStatus code, String message) {
        return ResponseEntity.status(code).body(Map.of("erreur", message));
    }
}
