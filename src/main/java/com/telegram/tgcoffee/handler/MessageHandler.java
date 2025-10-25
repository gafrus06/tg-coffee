package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.factory.MethodFactory;
import com.telegram.tgcoffee.manager.name.NameManager;
import com.telegram.tgcoffee.manager.start.StartManager;
import com.telegram.tgcoffee.service.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

@Component
@Slf4j
@RequiredArgsConstructor
public class MessageHandler {
    private final UserServiceImpl userService;
    private final StartManager startManager;
    private final NameManager nameManager;
    private final MethodFactory methodFactory;


    public BotApiMethod<?> answer(Message message, CoffeeBot coffeeBot) {
        switch (userService.getUserByUserId(message.getChatId()).getUserState()) {
            case WRITING_NAME_START -> {
                return startManager.answerMessage(message, coffeeBot);
            }
            case WRITING_NAME ->  {
                return nameManager.answerMessage(message, coffeeBot);
            }

        }
        return methodFactory.getDeleteMessage(message.getChatId(), message.getMessageId());
    }
}
