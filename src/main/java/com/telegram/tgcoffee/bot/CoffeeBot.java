package com.telegram.tgcoffee.bot;

import com.telegram.tgcoffee.dispatcher.UpdateDispatcher;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramWebhookBot;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@Slf4j

public class CoffeeBot extends TelegramWebhookBot {
    private final TelegramProperties telegramProperties;
    private final UpdateDispatcher updateDispatcher;

    @Autowired
    public CoffeeBot(TelegramProperties telegramProperties, UpdateDispatcher updateDispatcher) {
        super(telegramProperties.getToken());
        this.telegramProperties = telegramProperties;
        this.updateDispatcher = updateDispatcher;
    }


    @Override
    public BotApiMethod<?> onWebhookUpdateReceived(Update update) {
        return updateDispatcher.distribute(update, this);
    }
    @PostConstruct
    public void init(){
        try {
            SetWebhook setWebhook = SetWebhook.builder()
                    .url(telegramProperties.getPath())
                    .build();
            this.setWebhook(setWebhook);
            log.info("Webhook registered successfully: {}", telegramProperties.getPath() + getBotPath());
        } catch (TelegramApiException e) {
            log.error("Error setting webhook: {}", e.getMessage());
        }
    }

    @Override
    public String getBotPath() {
        return "/update";
    }

    @Override
    public String getBotUsername() {
        return telegramProperties.getUsername();
    }
}
