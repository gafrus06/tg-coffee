package com.telegram.tgcoffee.rest;

import com.telegram.tgcoffee.bot.CoffeeBot;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CoffeeController {
    private final CoffeeBot coffeeBot;

    @PostMapping("/callback/update")
    public BotApiMethod<?> listener (@RequestBody Update update) {
        log.info("Update received: {}", update);
        return coffeeBot.onWebhookUpdateReceived(update);
    }
}
