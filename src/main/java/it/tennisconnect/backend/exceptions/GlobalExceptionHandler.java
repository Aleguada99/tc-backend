package it.tennisconnect.backend.exceptions;

import it.tennisconnect.backend.dto.CommonDTOs;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Business exceptions ────────────────────────────────────────────────────
    @ExceptionHandler(ApiExceptions.ApiException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleApi(ApiExceptions.ApiException ex,
                                                          HttpServletRequest req) {
        return build(ex.getStatus(), ex.getStatus().getReasonPhrase(), ex.getMessage(),
                req.getRequestURI(), null);
    }

    // ── 403 da @PreAuthorize ───────────────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleAccessDenied(AccessDeniedException ex,
                                                                    HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Forbidden", "Accesso negato", req.getRequestURI(), null);
    }

    // ── 400 JSON malformato ────────────────────────────────────────────────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleNotReadable(HttpMessageNotReadableException ex,
                                                                   HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Malformed JSON", "Corpo della richiesta non valido",
                req.getRequestURI(), null);
    }

    // ── 400 tipo sbagliato nei path/query params ───────────────────────────────
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                    HttpServletRequest req) {
        String msg = "Valore non valido per il parametro '" + ex.getName() + "'";
        return build(HttpStatus.BAD_REQUEST, "Type mismatch", msg, req.getRequestURI(), null);
    }

    // ── 400 validazione @Valid ─────────────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleValidation(MethodArgumentNotValidException ex,
                                                                  HttpServletRequest req) {
        List<CommonDTOs.FieldError> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation failed", "Dati non validi",
                req.getRequestURI(), fields);
    }

    // ── 409 violazione unique/FK ───────────────────────────────────────────────
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleIntegrity(DataIntegrityViolationException ex,
                                                                 HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Conflict", "Risorsa già esistente o vincolo violato",
                req.getRequestURI(), null);
    }

    // ── 400 parametro mancante ─────────────────────────────────────────────────
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleMissingParam(MissingServletRequestParameterException ex,
                                                                    HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Missing parameter",
                "Parametro obbligatorio mancante: " + ex.getParameterName(),
                req.getRequestURI(), null);
    }

    // ── 405 metodo HTTP non supportato ────────────────────────────────────────
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<CommonDTOs.ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                          HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                ex.getMessage(), req.getRequestURI(), null);
    }

    // ── 500 fallback ───────────────────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonDTOs.ApiError> handleOther(Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error",
                ex.getMessage(), req.getRequestURI(), null);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private CommonDTOs.FieldError toFieldError(FieldError fe) {
        return new CommonDTOs.FieldError(fe.getField(), fe.getDefaultMessage());
    }

    private ResponseEntity<CommonDTOs.ApiError> build(HttpStatus status,
                                                       String error,
                                                       String message,
                                                       String path,
                                                       List<CommonDTOs.FieldError> fieldErrors) {
        return ResponseEntity.status(status).body(
                new CommonDTOs.ApiError(Instant.now(), status.value(), error, message, path, fieldErrors)
        );
    }
}
