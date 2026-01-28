package com.technonext.promo_engine.config.aspect.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Service
public class LoggingService implements LoggerStrategy {

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public void logStart(String className, String methodName, Object[] args) {
        log.info("🔷 START: {}.{}() with args: {}", className, methodName, Arrays.toString(args));
    }

    public void logEnd(String className, String methodName, Object result, long duration) {
        log.info("🟢 END: {}.{}() returned: {}", className, methodName, result);
        log.info("⏱ Duration: {} ms", duration);
    }

    public void logError(String className, String methodName, Throwable ex) {
        log.error("🔴 ERROR in {}.{}(): {}", className, methodName, ex.getMessage(), ex);
    }

    @Override
    public void logRequestPayload(String className, String methodName, Object[] args) {
        try {
            String argsJson = (args == null || args.length == 0) ? "[]" : mapper.writeValueAsString(args);
            log.info("📥 REQUEST PAYLOAD: {}.{}() with json: \n{}", className, methodName, argsJson);
        } catch (Exception e) {
            log.info("📥 REQUEST PAYLOAD: {}.{}() with args: {}", className, methodName, args);
        }
    }

    @Override
    public void logResponsePayload(String className, String methodName, Object result) {
        try {
            String resultJson = result == null ? "null" : mapper.writeValueAsString(result);
            log.info("📤 RESPONSE PAYLOAD: {}.{}() returned : {}", className, methodName, resultJson);
        } catch (Exception e) {
            log.info("📤 RESPONSE PAYLOAD: {}.{}() returned: {}", className, methodName, result);
        }
    }

}

