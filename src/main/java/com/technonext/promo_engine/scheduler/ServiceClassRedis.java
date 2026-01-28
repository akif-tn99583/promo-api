package com.technonext.promo_engine.scheduler;

import com.technonext.promo_engine.redis.service.RedisService;
import com.technonext.promo_engine.repository.ServiceClassRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component

public class ServiceClassRedis {
    private final RedisService redisService;
    private final ServiceClassRepository serviceClassRepository;

    //Todo: move to application.properties
    @Scheduled(fixedRate = 1800000) // 30 minutes in milliseconds
    public void updateServiceClassInRedis() {
        try {

            log.info("Starting service class update in Redis");
            // Fetch all service classes from the repository
            var serviceClasses = serviceClassRepository.findAll();
            log.info("Found {} service classes to update in Redis", serviceClasses.size());

            //evict previous data
            redisService.deleteKeysByPattern("promo-service:service-class");

            // Store each service class in Redis
            for (var serviceClass : serviceClasses) {
                redisService.set("promo-service:service-class"+serviceClass.getNormalizedName(), serviceClass.getId());
            }
            log.info("Successfully updated service classes in Redis");
        } catch (Exception e) {
            // Log the error if any exception occurs
            log.error("Error updating service classes in Redis", e);
        }
    }
}