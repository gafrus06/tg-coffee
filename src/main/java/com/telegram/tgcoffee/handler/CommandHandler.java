package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.factory.MethodFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

@Component
@Slf4j
@RequiredArgsConstructor
public class CommandHandler {
    private final MethodFactory methodFactory;

    public BotApiMethod<?> answer(Message message, CoffeeBot coffeeBot) {
        return methodFactory.getSendMessage(message.getChatId(), "привет", null);
    }
}
