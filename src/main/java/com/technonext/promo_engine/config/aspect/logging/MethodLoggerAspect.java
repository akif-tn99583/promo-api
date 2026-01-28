package com.technonext.promo_engine.config.aspect.logging;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class MethodLoggerAspect {

    private final LoggingService loggingService;

    @Pointcut("execution(* com.technonext.promo_engine..service..*(..))")
    public void serviceMethods() {}

    @Before("serviceMethods()")
    public void logServiceRequest(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String method = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        loggingService.logRequestPayload(className, method, args);
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logServiceResponse(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String method = joinPoint.getSignature().getName();

        loggingService.logResponsePayload(className, method, result);
    }

    @Around("serviceMethods()")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        Object[] args = joinPoint.getArgs();

        loggingService.logStart(className, methodName, args);

        Object result;
        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            loggingService.logEnd(className, methodName, result, duration);
        } catch (Throwable ex) {
            loggingService.logError(className, methodName, ex);
            throw ex;
        }

        return result;
    }
}
