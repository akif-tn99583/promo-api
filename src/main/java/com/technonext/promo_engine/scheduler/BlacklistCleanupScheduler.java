package com.technonext.promo_engine.scheduler;

import com.technonext.promo_engine.service.UserBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Log4j2
@RequiredArgsConstructor
@Component
public class BlacklistCleanupScheduler {

    private final UserBlacklistService userBlacklistService;

    @Scheduled(cron = "0 0 0 * * *")
    public void executeBlacklistCleanup() {
        try {
            log.info("Starting Daily blacklist cleanup");

            userBlacklistService.performBlacklistCleanup();

            log.info("Blacklist cleanup completed successfully");
        } catch (Exception e) {
            log.error("Error executing blacklist cleanup", e);
        }
    }

}
