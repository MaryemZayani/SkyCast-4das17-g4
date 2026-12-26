package tn.esprit.skycast.stationservice.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(
            ResourceNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .get(0)
                .getDefaultMessage();

        return ResponseEntity.badRequest().body(message);
    }

    // OpenFeign : ville introuvable
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> handleFeignNotFound(
            FeignException.NotFound ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Ville introuvable");
    }

    // OpenFeign : service indisponible
    @ExceptionHandler({
            FeignException.ServiceUnavailable.class,
            RetryableException.class
    })
    public ResponseEntity<String> handleFeignUnavailable(
            FeignException ex) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Ville Service indisponible");
    }

    // OpenFeign : réponse illisible
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> handleDecodeException(
            DecodeException ex) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Réponse illisible de Ville Service");
    }

    // OpenFeign : autres erreurs
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> handleFeignException(
            FeignException ex) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Erreur de communication avec Ville Service");
    }
}