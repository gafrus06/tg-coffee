package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.factory.MethodFactory;
import com.telegram.tgcoffee.manager.menu.MenuManager;
import com.telegram.tgcoffee.manager.order.OrderManager;
import com.telegram.tgcoffee.manager.start.StartManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;

import static com.telegram.tgcoffee.data.CommandData.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class CommandHandler {
    private final MethodFactory methodFactory;
    private final StartManager startManager;
    private final MenuManager menuManager;
    private final OrderManager orderManager;

    public BotApiMethod<?> answer(Message message, CoffeeBot coffeeBot) {
        switch (message.getText()) {
            case START -> { return startManager.answerCommand(message, coffeeBot); }
            case MENU  -> { return menuManager.answerCommand(message, coffeeBot); }
            case CANCEL -> { return orderManager.cancelOrder(message); }
        }

        return methodFactory.getDeleteMessage(message.getChatId(), message.getMessageId() - 1);
    }
}
