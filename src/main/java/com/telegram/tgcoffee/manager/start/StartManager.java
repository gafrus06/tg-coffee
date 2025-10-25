package com.telegram.tgcoffee.manager.start;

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
@RequiredArgsConstructor
@Slf4j
public class StartManager extends AbstractManager {
    private final UserServiceImpl userService;
    private final MethodFactory methodFactory;
    private final KeyboardFactory keyboardFactory;

    @Override
    public BotApiMethod<?> answerCommand(Message message, CoffeeBot bot) {
        return commandStart(message, bot);
    }


    @Override
    public BotApiMethod<?> answerMessage(Message message, CoffeeBot bot) {
        switch (userService.getUserByUserId(message.getChatId()).getUserState()) {
            case WRITING_NAME_START -> {
                return setUserName(message, bot);
            }
        }
        return null;
    }


    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, CoffeeBot bot) {
        return openMenu(callbackQuery, bot);
    }

    private BotApiMethod<?> openMenu(CallbackQuery callbackQuery, CoffeeBot bot) {
        String data = callbackQuery.getData();
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();
        try {
            bot.execute(methodFactory.getRemoveKeyboard(chatId, messageId));
        } catch (TelegramApiException e) {
            log.error("Ошибка при удалении клавиатуры", e);
        }

        switch (data.split("_")[0]) {
            case "true" -> {
                userService.updateUser(chatId, user -> {
                    user.setConsentMarketing(true);
                });
                return methodFactory.getSendMessage(chatId, "Готово ✅", keyboardFactory.getInlineKeyboard(List.of("Перейти в меню"), List.of(1), List.of(MENU_OPEN)));
            }
            case "false" -> {
                userService.updateUser(chatId, user -> {
                    user.setConsentMarketing(false);
                });
                return methodFactory.getSendMessage(chatId, "Готово ✅", keyboardFactory.getInlineKeyboard(List.of("Перейти в меню"), List.of(1), List.of(MENU_OPEN)));
            }
        }
        return null;
    }


    private BotApiMethod<?> commandStart(Message message, CoffeeBot bot) {

        userService.updateUser(message.getChatId(), user -> {
            user.setUserState(UserState.WRITING_NAME_START);
        });
        return methodFactory.getSendMessage(message.getChatId(), """
                ☕️Добро пожаловать в CoffeeStart!☕️
                
                Чтобы сделать заказ, введите свое имя 👤
                """, null);
    }

    public BotApiMethod<?> setUserName(Message message, CoffeeBot bot) {
        Long id = message.getChatId();
        userService.updateUser(id, user -> {

            user.setUserState(UserState.SELECTED);
            user.setFirstName(message.getText());

        });

        return methodFactory.getSendMessage(message.getChatId(),
                "\uD83D\uDC4B Привет, " + userService.getUserByUserId(id).getFirstName()
                        + "\nХочешь получать рассылку о новый акциях и событиях? \uD83D\uDCE2",
                keyboardFactory.getInlineKeyboard(List.of("Да", "Нет"),
                        List.of(1, 1),
                        List.of(TRUE_CONSENT_MARKETING, FALSE_CONSENT_MARKETING)));
    }
}
