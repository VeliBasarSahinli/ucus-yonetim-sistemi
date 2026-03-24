package com.example.reference_manager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.reference_manager.service.KafkaProducerService;
import org.springframework.http.ProblemDetail;
import java.time.Instant;
import java.net.URI;
import java.util.stream.Collectors;

/**
 * Global Exception Handler
 * 
 * Tüm Controller'lardan fırlatılan hataları merkezi olarak yakalar ve
 * standart bir JSON formatında istemciye (Frontend/Postman) döner.
 * 
 * Bu sayede:
 * 1. Hata yönetimi tek bir yerde toplanır (DRY prensibi)
 * 2. Stack trace'ler istemciye sızmaz (Güvenlik)
 * 3. Tutarlı hata formatı sağlanır (API standardizasyonu)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final KafkaProducerService kafkaProducerService;

    public GlobalExceptionHandler(KafkaProducerService kafkaProducerService) {
        this.kafkaProducerService = kafkaProducerService;
    }

    // ============================================================
    // 1. KAYNAK BULUNAMADI (404 Not Found)
    // ============================================================
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        return buildProblemDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ============================================================
    // 2. GENEL RUNTIME EXCEPTION (500 Internal Server Error)
    // ============================================================
    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail handleRuntimeException(RuntimeException ex) {
        sendErrorToKafka(ex, HttpStatus.INTERNAL_SERVER_ERROR);
        return buildProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    // ============================================================
    // 3. VERİ TUTARLILIĞI HATASI (409 Conflict / 400 Bad Request)
    // ============================================================
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String rootCause = ex.getMostSpecificCause().getMessage();
        HttpStatus status = HttpStatus.CONFLICT;
        String detail = "Veri tutarlılığı hatası.";

        if (rootCause.contains("Duplicate entry")) {
            detail = "Bu kayıt zaten sistemde mevcut.";
        } else if (rootCause.contains("Data truncation")) {
            status = HttpStatus.BAD_REQUEST;
            detail = "Girdiğiniz veri izin verilen uzunluğu aşıyor.";
        } else if (rootCause.contains("foreign key")) {
            detail = "Bu kayıt başka kayıtlarla ilişkili olduğu için işlem yapılamıyor.";
        } else if (rootCause.contains("cannot be null")) {
            status = HttpStatus.BAD_REQUEST;
            detail = "Zorunlu bir alan boş bırakılamaz.";
        }

        return buildProblemDetail(status, detail);
    }

    // ============================================================
    // 4. JPA KAYIT BULUNAMADI (404 Not Found)
    // ============================================================
    @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFound(jakarta.persistence.EntityNotFoundException ex) {
        return buildProblemDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ============================================================
    // 5. GEÇERSİZ İSTEK BODY (400 Bad Request)
    // ============================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "Validasyon hatası: " + errors);
    }

    // ============================================================
    // 6. TİP UYUMSUZLUĞU (400 Bad Request)
    // ============================================================
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = String.format(
                "'%s' parametresi için '%s' değeri geçersiz. Beklenen tip: %s",
                ex.getName(), ex.getValue(), getRequiredTypeName(ex));
        return buildProblemDetail(HttpStatus.BAD_REQUEST, detail);
    }

    private String getRequiredTypeName(MethodArgumentTypeMismatchException ex) {
        Class<?> requiredType = ex.getRequiredType();
        return (requiredType != null) ? requiredType.getSimpleName() : "bilinmiyor";
    }

    // ============================================================
    // 7. GENEL EXCEPTION (500 Internal Server Error)
    // ============================================================
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleAllExceptions(Exception ex) {
        sendErrorToKafka(ex, HttpStatus.INTERNAL_SERVER_ERROR);
        return buildProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen sunucu hatası.");
    }

    private void sendErrorToKafka(Exception ex, HttpStatus status) {
        try {
            com.example.reference_manager.event.ErrorEvent errorEvent = new com.example.reference_manager.event.ErrorEvent();
            errorEvent.setMessage(ex.getMessage());
            errorEvent.setStatus(status.value());
            errorEvent.setServiceName("reference-manager");
            errorEvent.setTimestamp(Instant.now());
            kafkaProducerService.sendErrorMessage(errorEvent);
        } catch (Exception e) {
            System.err.println("Kritik Hata: Kafka'ya log atılamadı! " + e.getMessage());
        }
    }

    // ============================================================
    // YARDIMCI METOD: ProblemDetail Oluşturucu
    // ============================================================
    private ProblemDetail buildProblemDetail(HttpStatus status, String detail) {
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String safeDetail = (detail != null) ? detail : "No error details provided";

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, safeDetail);
        problemDetail.setTitle(status.getReasonPhrase());
        problemDetail.setInstance(URI.create("/api/reference-manager"));
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("service", "reference-manager");
        return problemDetail;
    }
}