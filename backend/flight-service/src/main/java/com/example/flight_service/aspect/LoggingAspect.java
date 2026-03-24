package com.example.flight_service.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//@Aspect
//@Component
public class LoggingAspect {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    // Controller ve Service katmanındaki TÜM metotları hedef alıyoruz
    @Pointcut("execution(* com.example.flight_service.controller..*.*(..)) || " +
            "execution(* com.example.flight_service.service..*.*(..))")
    public void applicationPackagePointcut() {
    }

    // Metoda GİRMEDEN hemen önce
    @Before("applicationPackagePointcut()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Giris: {} - Argumanlar: {}",
                joinPoint.getSignature().toShortString(),
                joinPoint.getArgs());
    }

    // Metot BAŞARIYLA bittikten sonra
    @AfterReturning(pointcut = "applicationPackagePointcut()", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        log.info("Cikis: {} - Sonuc: {}",
                joinPoint.getSignature().toShortString(),
                result);
    }
}