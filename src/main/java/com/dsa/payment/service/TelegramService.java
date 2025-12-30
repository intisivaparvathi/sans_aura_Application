package com.dsa.payment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class TelegramService {

    private static final Logger log = LoggerFactory.getLogger(TelegramService.class);

    @Value("${app.telegram.bot.link:}")
    private String botLink;

    public boolean addUserToBot(String username) {
        // Placeholder for actual Telegram API call logic.
        log.info("Mocking adding user to Telegram Bot: {}", username);
        log.debug("Bot Link: {}", botLink);

        // Simulate success by default — replace with real API call later
        return true;
    }

    @Async
    public void addUserToBotAsync(String username) {
        try {
            boolean ok = addUserToBot(username);
            if (ok) {
                log.info("Successfully added {} to Telegram (async)", username);
            } else {
                log.warn("Failed to add {} to Telegram (async)", username);
            }
        } catch (Exception e) {
            log.error("Exception while adding {} to Telegram (async)", username, e);
        }
    }
}
