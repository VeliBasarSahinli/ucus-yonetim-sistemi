package com.example.reference_manager.filter;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_LOG_VAR_NAME = "correlationId";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Gelen istekte ID var mı kontrol et
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);

        // 2. Yoksa yeni oluştur
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        // 3. Response'a ekle (Client da bilsin)
        response.addHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            // 4. MDC'ye koy (Loglara otomatik eklenecek)
            MDC.put(CORRELATION_ID_LOG_VAR_NAME, correlationId);

            // 5. Yola devam et (Controller'a git)
            filterChain.doFilter(request, response);
        } finally {
            // 6. Temizlik (Thread Local olduğu için temizlemek zorundayız)
            MDC.remove(CORRELATION_ID_LOG_VAR_NAME);
        }
    }
}
