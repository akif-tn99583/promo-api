package com.technonext.promo_engine.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.promo_engine.model.event.UserOnBoardedEvent;
import com.technonext.promo_engine.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserOnboardingConsumer {

    private final UserService userService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${spring.kafka.topics.userCreated}", groupId = "promo-service-group")
    public void consume(String message) {
        try {
            UserOnBoardedEvent event = objectMapper.readValue(message, UserOnBoardedEvent.class);
            userService.onBoardUser(event);
            log.info("User created successfully {}", event.getUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

