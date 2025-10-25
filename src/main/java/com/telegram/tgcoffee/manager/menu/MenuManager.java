package com.telegram.tgcoffee.manager.menu;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.entity.enums.UserState;
import com.telegram.tgcoffee.factory.KeyboardFactory;
import com.telegram.tgcoffee.factory.MethodFactory;
import com.telegram.tgcoffee.manager.AbstractManager;
import com.telegram.tgcoffee.service.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

import static com.telegram.tgcoffee.data.CallbackData.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class MenuManager extends AbstractManager {
    private final UserServiceImpl userService;
    private final MethodFactory methodFactory;
    private final KeyboardFactory keyboardFactory;


    @Override
    public BotApiMethod<?> answerCommand(Message message, CoffeeBot bot) {
        return commandMenu(message, bot);
    }



    @Override
    public BotApiMethod<?> answerMessage(Message message, CoffeeBot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, CoffeeBot bot) {
        return callbackMenu(callbackQuery, bot);
    }

    private BotApiMethod<?> callbackMenu(CallbackQuery callbackQuery, CoffeeBot bot) {
        Long id = callbackQuery.getMessage().getChatId();
        userService.updateUser(id, user -> user.setUserState(UserState.SELECTED));
        try {
            bot.execute(
                    methodFactory.getDeleteMessage(id, callbackQuery.getMessage().getMessageId())
            );
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }

        return methodFactory.getSendMessage(id, "\uD83C\uDF00 Меню бота CoffeeStart \uD83C\uDF00 \n\nВаше имя: " + userService.getUserByUserId(id).getFirstName(),
                keyboardFactory.getInlineKeyboard(
                        List.of("☕\uFE0F Сделать заказ ", "\uD83E\uDDF0 Панель администратора", "✏\uFE0F Изменить имя"),
                        List.of(1, 1, 1),
                        List.of(ORDER_START_OPEN_FROM_MENU, ADMIN_PANEL_OPEN_FROM_MENU, UPDATE_NAME_OPEN_FROM_MENU)
                ));
    }

    private BotApiMethod<?> commandMenu(Message message, CoffeeBot bot) {
        Long id = message.getChatId();
        userService.updateUser(id, user -> user.setUserState(UserState.SELECTED));
        try {
            bot.execute(
                    methodFactory.getDeleteMessage(id, message.getMessageId()-1)
            );
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }

        return methodFactory.getSendMessage(id, "\uD83C\uDF00 Меню бота CoffeeStart \uD83C\uDF00 \n\nВаше имя: " + userService.getUserByUserId(id).getFirstName(),
                keyboardFactory.getInlineKeyboard(
                        List.of("☕\uFE0F Сделать заказ ", "\uD83E\uDDF0 Панель администратора", "✏\uFE0F Изменить имя"),
                        List.of(1, 1, 1),
                        List.of(ORDER_START_OPEN_FROM_MENU, ADMIN_PANEL_OPEN_FROM_MENU, UPDATE_NAME_OPEN_FROM_MENU)
                ));
    }
}
