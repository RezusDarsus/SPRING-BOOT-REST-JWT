package com.rezi.rest.logging;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RestLoggingInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String transactionId = MDC.get(TransactionIdFilter.TRANSACTION_ID_KEY);

        log.info("→ Incoming request: [{}] {} | Tx-ID: {}", method, uri, transactionId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        int status = response.getStatus();
        String uri = request.getRequestURI();
        String transactionId = MDC.get(TransactionIdFilter.TRANSACTION_ID_KEY);

        if (ex != null) {
            log.error("✖ Request failed: [{}] {} | Status: {} | Tx-ID: {} | Error: {}",
                    request.getMethod(), uri, status, transactionId, ex.getMessage());
        } else {
            log.info("✓ Request completed: [{}] {} | Status: {} | Tx-ID: {}",
                    request.getMethod(), uri, status, transactionId);
        }
    }
}
