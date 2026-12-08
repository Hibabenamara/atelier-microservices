package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Transforme les erreurs (locales et distantes) en réponses HTTP propres.
 * Spring choisit le handler dont l'exception est la plus spécifique :
 * NotFound / RetryableException / DecodeException passent avant FeignException.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public record ApiError(LocalDateTime timestamp, int status, String error,
                           String message, String path) {
    }

    // Candidat ou job introuvable chez le fournisseur -> 404
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ApiError> handleNotFound(FeignException.NotFound ex, HttpServletRequest req) {
        String url = ex.request() != null ? ex.request().url() : "service distant";
        return build(HttpStatus.NOT_FOUND, "Ressource introuvable : " + url, req);
    }

    // Service enregistré mais injoignable (connexion refusée, timeout) -> 503
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ApiError> handleRetryable(RetryableException ex, HttpServletRequest req) {
        log.warn("Service distant injoignable : {}", ex.getMessage());
        return build(HttpStatus.SERVICE_UNAVAILABLE,
                "Service distant indisponible, réessayez plus tard", req);
    }

    // JSON distant illisible pour le DTO -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ApiError> handleDecode(DecodeException ex, HttpServletRequest req) {
        log.error("Réponse distante illisible : {}", ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY,
                "Réponse invalide reçue du service distant", req);
    }

    // Autres erreurs Feign :
    //  - 503 / pas de réponse (service absent d'Eureka : le LoadBalancer renvoie 503) -> 503
    //  - autre erreur du fournisseur (500, ...) -> 502
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handleFeign(FeignException ex, HttpServletRequest req) {
        log.warn("Erreur Feign (status {}) : {}", ex.status(), ex.getMessage());
        if (ex.status() == 503 || ex.status() < 0) {
            return build(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service distant indisponible ou absent d'Eureka", req);
        }
        return build(HttpStatus.BAD_GATEWAY,
                "Erreur renvoyée par le service distant (" + ex.status() + ")", req);
    }

    // Règles métier levées avec ResponseStatusException (400, 404, 409)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatus(ResponseStatusException ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return build(status, ex.getReason(), req);
    }

    // @Valid sur le corps de la requête -> 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex,
                                                     HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return build(HttpStatus.BAD_REQUEST, msg, req);
    }

    // Filet de sécurité : contrainte d'unicité (candidateId, jobId) en cas de requêtes simultanées
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex,
                                                    HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Ce candidat a déjà postulé à cette offre", req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest req) {
        ApiError body = new ApiError(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
