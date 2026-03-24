package com.example.flight_service.exception;

import com.example.flight_service.event.ErrorEvent;
import com.example.flight_service.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final KafkaProducerService kafkaProducerService;

    // ============================================================
    // 1. UÇUŞ BULUNAMADI (404 Not Found)
    // ============================================================
    @ExceptionHandler(FlightNotFoundException.class)
    public ProblemDetail handleFlightNotFound(FlightNotFoundException ex) {
        log.error("Uçuş bulunamadı: {}", ex.getMessage());
        createErrorEvent(ex.getMessage(), HttpStatus.NOT_FOUND.value());
        return buildProblemDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // ============================================================
    // 2. GEÇERSİZ REFERANS VERİSİ (400 Bad Request)
    // ============================================================
    @ExceptionHandler(ReferenceNotFoundException.class)
    public ProblemDetail handleReferenceNotFound(ReferenceNotFoundException ex) {
        log.error("Geçersiz referans verisi: {}", ex.getMessage());
        createErrorEvent(ex.getMessage(), HttpStatus.BAD_REQUEST.value());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ============================================================
    // 3. İŞ KURALI HATASI (400 Bad Request)
    // ============================================================
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        log.error("İş kuralı hatası: {}", ex.getMessage());
        createErrorEvent(ex.getMessage(), HttpStatus.BAD_REQUEST.value());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ============================================================
    // 4. VALIDASYON HATALARI (400 Bad Request)
    // ============================================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage = "Validasyon hatasi: " + ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.error(errorMessage);
        createErrorEvent(errorMessage, HttpStatus.BAD_REQUEST.value());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, errorMessage);
    }

    // ============================================================
    // 5. GENEL RUNTIME EXCEPTION (Bad Request)
    // ============================================================
    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception yakalandi: {}", ex.getMessage());
        createErrorEvent(ex.getMessage(), HttpStatus.BAD_REQUEST.value());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ============================================================
    // 6. GENEL EXCEPTION (500 Internal Server Error)
    // ============================================================
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneralException(Exception ex) {
        log.error("Beklenmeyen hata: {}", ex.getMessage(), ex);
        String message = "Sunucu hatasi: " + ex.getMessage();
        createErrorEvent(message, HttpStatus.INTERNAL_SERVER_ERROR.value());
        return buildProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    private void createErrorEvent(String message, int status) {
        ErrorEvent event = new ErrorEvent();
        event.setMessage(message);
        event.setStatus(status);
        event.setServiceName("flight-service");
        event.setTimestamp(Instant.now());

        // Kafka'ya hata olayını bildir
        try {
            kafkaProducerService.sendErrorMessage(event);
        } catch (Exception e) {
            log.error("Hata eventi Kafka'ya gönderilemedi: {}", e.getMessage());
        }
    }

    private ProblemDetail buildProblemDetail(HttpStatus status, String detail) {
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String safeDetail = (detail != null) ? detail : "No error details provided";

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, safeDetail);
        problemDetail.setTitle(status.getReasonPhrase());
        problemDetail.setInstance(URI.create("/api/flights"));
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("service", "flight-service");
        return problemDetail;
    }
}
