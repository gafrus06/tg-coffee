package com.telegram.tgcoffee.manager.name;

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

import static com.telegram.tgcoffee.data.CallbackData.MENU_OPEN;

@Component
@Slf4j
@RequiredArgsConstructor
public class NameManager extends AbstractManager {

    private final UserServiceImpl userService;
    private final MethodFactory methodFactory;
    private final KeyboardFactory keyboardFactory;

    @Override
    public BotApiMethod<?> answerCommand(Message message, CoffeeBot bot) {
        return null;
    }

    @Override
    public BotApiMethod<?> answerMessage(Message message, CoffeeBot bot) {
        return updateName(message, bot);
    }



    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery callbackQuery, CoffeeBot bot) {
        return setUserName(callbackQuery, bot);
    }

    private BotApiMethod<?> setUserName(CallbackQuery callbackQuery, CoffeeBot bot) {
        try {
            bot.execute(methodFactory.getRemoveKeyboard(callbackQuery.getMessage().getChatId(), callbackQuery.getMessage().getMessageId()));
        } catch (TelegramApiException e) {
            log.error("Ошибка удаления сообщения {}", e.getMessage());
        }
        userService.updateUser(callbackQuery.getMessage().getChatId(), user -> {
            user.setUserState(UserState.WRITING_NAME);
        });
        return methodFactory.getSendMessage(callbackQuery.getMessage().getChatId(),
                "Введите ваше имя 👤", null);
    }

    private BotApiMethod<?> updateName(Message message, CoffeeBot bot) {
        Long id = message.getChatId();
        userService.updateUser(id, user -> {
            user.setUserState(UserState.SELECTED);
            user.setFirstName(message.getText());
        });
        return methodFactory.getSendMessage(
                id,
                "Готово ✅",
                keyboardFactory.getInlineKeyboard(
                        List.of("Перейти в меню"),
                        List.of(1),
                        List.of(MENU_OPEN)
                )
        );
    }

}
