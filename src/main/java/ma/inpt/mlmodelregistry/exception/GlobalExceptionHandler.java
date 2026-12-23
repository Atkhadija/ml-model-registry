
package ma.inpt.mlmodelregistry.exception;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400 : Corps de requête invalide
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex) {

        return ResponseEntity.badRequest().body(
                Map.of("error", "BODY_NOT_VALID")
        );
    }

    // 400 : Paramètres invalides
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<?> handleInvalidParams(Exception ex) {

        return ResponseEntity.badRequest().body(
                Map.of("error", "PARAMS_NOT_VALID")
        );
    }

    // 404 : Ressource inexistante
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handleResourceNotFound(
            EntityNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "RESOURCE_NOT_FOUND")
        );
    }

    // 404 : Route inexistante
    @ExceptionHandler({
            NoHandlerFoundException.class,
            NoResourceFoundException.class
    })
    public ResponseEntity<?> handlePathNotFound(Exception ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "PATH_NOT_FOUND")
        );
    }

    // Gestion des erreurs HTTP personnalisées, notamment 409
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatus(
            ResponseStatusException ex) {

        HttpStatus status = HttpStatus.valueOf(
                ex.getStatusCode().value()
        );

        String error;

        if (status == HttpStatus.CONFLICT) {
            error = "CONFLICT";
        } else {
            error = "REQUEST_ERROR";
        }

        return ResponseEntity.status(status).body(
                Map.of("error", error)
        );
    }

    // 500 : Erreur interne du serveur
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneral(Exception ex) {

        return ResponseEntity.internalServerError().body(
                Map.of("error", "SERVER_ERROR")
        );
    }
}
