package com.telegram.tgcoffee.manager;

import com.telegram.tgcoffee.bot.CoffeeBot;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public abstract class AbstractManager {
    public abstract BotApiMethod<?> answerCommand(Message message, CoffeeBot bot);
    public abstract BotApiMethod<?> answerMessage(Message message, CoffeeBot bot);
    public abstract BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, CoffeeBot bot);
}
