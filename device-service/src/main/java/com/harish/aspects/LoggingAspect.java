package com.harish.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final int MAX_LOG_VALUE_LENGTH = 300;
    private static final long SLOW_SERVICE_THRESHOLD_MS = 500;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern SENSITIVE_FIELD_PATTERN = Pattern.compile(
            "(?i)(password|token|secret|authorization|apiKey|email)=([^,)}\\s]+)"
    );

    @Pointcut("execution(* com.harish.services.*.*(..))")
    public void serviceMethods() {
    }

    @Around("serviceMethods()")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        String method = joinPoint.getSignature().toShortString();
        if (log.isDebugEnabled()) {
            log.debug("Starting service method {} with args {}", method, sanitize(joinPoint.getArgs()));
        } else {
            log.info("Starting service method {}", method);
        }
        try {
            Object result = joinPoint.proceed();
            long elapsedMs = elapsedMillis(start);
            logSuccess(method, result, elapsedMs);
            return result;
        } catch (Throwable exception) {
            long elapsedMs = elapsedMillis(start);
            log.warn("Service method {} failed in {} ms with {}: {}",
                    method, elapsedMs, exception.getClass().getSimpleName(), sanitize(exception.getMessage()));
            throw exception;
        }
    }

    private void logSuccess(String method, Object result, long elapsedMs) {
        if (elapsedMs >= SLOW_SERVICE_THRESHOLD_MS) {
            log.warn("Service method {} completed slowly in {} ms", method, elapsedMs);
            return;
        }
        if (log.isDebugEnabled()) {
            log.debug("Service method {} completed in {} ms with result {}", method, elapsedMs, sanitize(result));
            return;
        }
        log.info("Service method {} completed in {} ms", method, elapsedMs);
    }

    private long elapsedMillis(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    private String sanitize(Object[] values) {
        return Arrays.stream(values)
                .map(this::sanitize)
                .toList()
                .toString();
    }

    private String sanitize(Object value) {
        if (value == null) {
            return "null";
        }
        String sanitized = String.valueOf(value);
        sanitized = EMAIL_PATTERN.matcher(sanitized).replaceAll("[masked-email]");
        sanitized = SENSITIVE_FIELD_PATTERN.matcher(sanitized).replaceAll("$1=[masked]");

        if (sanitized.length() <= MAX_LOG_VALUE_LENGTH) {
            return sanitized;
        }
        return sanitized.substring(0, MAX_LOG_VALUE_LENGTH) + "...";
    }

}
