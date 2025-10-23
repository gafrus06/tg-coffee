package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
@Slf4j
@RequiredArgsConstructor
public class CallbackHandler {


    public BotApiMethod<?> answer(CallbackQuery callbackQuery, CoffeeBot coffeeBot) {
        return null;
    }
}
