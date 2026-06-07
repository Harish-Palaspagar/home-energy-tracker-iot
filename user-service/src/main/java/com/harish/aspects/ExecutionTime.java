package com.harish.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class ExecutionTime {

    private static final long SLOW_CONTROLLER_THRESHOLD_MS = 1000;

    @Pointcut("execution(* com.harish.controllers.*.*(..))")
    public void controllerMethods() {
    }

    @Around("controllerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        String signature = pjp.getSignature().toShortString();
        try {
            Object result = pjp.proceed();
            long elapsedMs = elapsedMillis(start);
            logSuccess(signature, result, elapsedMs);
            return result;
        } catch (Throwable exception) {
            long elapsedMs = elapsedMillis(start);
            log.warn("Controller method {} failed in {} ms with {}: {}",
                    signature, elapsedMs, exception.getClass().getSimpleName(), exception.getMessage());
            throw exception;
        }
    }

    private void logSuccess(String signature, Object result, long elapsedMs) {
        String status = extractStatus(result);
        if (elapsedMs >= SLOW_CONTROLLER_THRESHOLD_MS) {
            log.warn("Controller method {} completed slowly in {} ms with status {}", signature, elapsedMs, status);
            return;
        }

        log.info("Controller method {} completed in {} ms with status {}", signature, elapsedMs, status);
    }

    private String extractStatus(Object result) {
        if (result instanceof ResponseEntity<?> response) {
            return String.valueOf(response.getStatusCode().value());
        }
        return "unknown";
    }

    private long elapsedMillis(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

}
