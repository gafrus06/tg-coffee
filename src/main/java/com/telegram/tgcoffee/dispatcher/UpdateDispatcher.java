package com.telegram.tgcoffee.dispatcher;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.handler.CallbackHandler;
import com.telegram.tgcoffee.handler.CommandHandler;
import com.telegram.tgcoffee.handler.MessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
@Slf4j
public class UpdateDispatcher {
    private final CommandHandler commandHandler;
    private final CallbackHandler callbackHandler;
    private final MessageHandler messageHandler;


    public BotApiMethod<?> distribute(Update update, CoffeeBot coffeeBot) {
        if(update.hasCallbackQuery()){
            return callbackHandler.answer(update.getCallbackQuery(), coffeeBot);
        }
        if(update.hasMessage()){

            Message message = update.getMessage();
            if(message.hasText()){
                if(message.getText().charAt(0) == '/'){

                    return commandHandler.answer(message, coffeeBot);
                }
            }
            return messageHandler.answer(message, coffeeBot);
        }
        return null;
    }
}
