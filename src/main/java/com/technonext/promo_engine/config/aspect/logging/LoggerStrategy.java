package com.technonext.promo_engine.config.aspect.logging;

public interface LoggerStrategy {
    void logStart(String className, String methodName, Object[] args);
    void logEnd(String className, String methodName, Object result, long duration);
    void logError(String className, String methodName, Throwable ex);
    void logRequestPayload(String className, String methodName, Object[] args);
    void logResponsePayload(String className, String methodName, Object result);
}
