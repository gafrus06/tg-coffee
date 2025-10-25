package com.telegram.tgcoffee.handler;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.manager.menu.MenuManager;
import com.telegram.tgcoffee.manager.name.NameManager;
import com.telegram.tgcoffee.manager.order.OrderManager;
import com.telegram.tgcoffee.manager.payment.PaymentManager;
import com.telegram.tgcoffee.manager.start.StartManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

import static com.telegram.tgcoffee.data.CallbackData.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class CallbackHandler {
    private final MenuManager menuManager;
    private final StartManager startManager;
    private final NameManager nameManager;
    private final OrderManager orderManager;
    private final PaymentManager paymentManager;

    public BotApiMethod<?> answer(CallbackQuery callbackQuery, CoffeeBot coffeeBot) {
        String data = callbackQuery.getData();

        // точные совпадения
        switch (data) {
            case MENU_OPEN -> { return menuManager.answerCallbackQuery(callbackQuery, coffeeBot); }
            case TRUE_CONSENT_MARKETING, FALSE_CONSENT_MARKETING -> { return startManager.answerCallbackQuery(callbackQuery, coffeeBot); }
            case UPDATE_NAME_OPEN_FROM_MENU -> { return nameManager.answerCallbackQuery(callbackQuery, coffeeBot); }
            case ORDER_START_OPEN_FROM_MENU, ORDER_START, ORDER_CART_OPEN -> { return orderManager.answerCallbackQuery(callbackQuery, coffeeBot); }
            case ORDER_CHECKOUT, PAY_BACK_TO_CART -> { return paymentManager.answerCallbackQuery(callbackQuery, coffeeBot); }
        }

        // префиксы заказа
        if (data.startsWith(ORDER_CAT_PREFIX) || data.startsWith(ORDER_ITEM_PREFIX) || data.startsWith(ORDER_VAR_PREFIX)) {
            return orderManager.answerCallbackQuery(callbackQuery, coffeeBot);
        }

        // префиксы оплаты
        if (data.startsWith(PAY_METHOD_PREFIX) || data.startsWith(PAY_CONFIRM_PREFIX)) {
            return paymentManager.answerCallbackQuery(callbackQuery, coffeeBot);
        }

        return null;
    }
}