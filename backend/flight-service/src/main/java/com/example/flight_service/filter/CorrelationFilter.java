package com.example.flight_service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_LOG_VAR_NAME = "correlationId";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Gelen başlığı kontrol et
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);

        // 2. ID yoksa yenisini oluştur
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        // 3. Response başlığına ekle
        response.addHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            // 4. Loglama bağlamına (MDC) yerleştir
            MDC.put(CORRELATION_ID_LOG_VAR_NAME, correlationId);

            // 5. Zinciri devam ettir (İsteği bir sonraki filtreye veya Controller'a yolla)
            filterChain.doFilter(request, response);
        } finally {
            // 6. Mutlaka temizle!
            MDC.remove(CORRELATION_ID_LOG_VAR_NAME);
        }
    }
}