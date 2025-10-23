package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

@Component
@Slf4j
@RequiredArgsConstructor
public class MessageHandler {


    public BotApiMethod<?> answer(Message message, CoffeeBot coffeeBot) {
        return null;
    }
}
