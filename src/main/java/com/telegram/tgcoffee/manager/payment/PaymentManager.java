// PaymentManager.java (ключевые места)
package com.telegram.tgcoffee.manager.payment;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.entity.Cart;
import com.telegram.tgcoffee.entity.Order;
import com.telegram.tgcoffee.entity.Payment;
import com.telegram.tgcoffee.entity.User;
import com.telegram.tgcoffee.entity.enums.PaymentMethod;
import com.telegram.tgcoffee.factory.KeyboardFactory;
import com.telegram.tgcoffee.factory.MethodFactory;
import com.telegram.tgcoffee.manager.AbstractManager;
import com.telegram.tgcoffee.service.CartServiceImpl;
import com.telegram.tgcoffee.service.OrderServiceImpl;
import com.telegram.tgcoffee.service.PaymentServiceImpl;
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
public class PaymentManager extends AbstractManager {
    private final UserServiceImpl userService;
    private final CartServiceImpl cartService;
    private final OrderServiceImpl orderService;
    private final PaymentServiceImpl paymentService;
    private final MethodFactory methodFactory;
    private final KeyboardFactory keyboardFactory;

    @Override public BotApiMethod<?> answerCommand(Message message, CoffeeBot bot) { return null; }
    @Override public BotApiMethod<?> answerMessage(Message message, CoffeeBot bot) { return null; }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery cq, CoffeeBot bot) {
        final String data = cq.getData();

        // 1) Мгновенный ACK, чтобы погасить спиннер
        try {
            bot.execute(methodFactory.getAnswerCallbackQuery(cq.getId(), ""));
        } catch (TelegramApiException e) {
            log.warn("Failed to ACK callback (payment): {}", e.getMessage());
        }

        // 2) Дальше обычный роутинг
        if (ORDER_CHECKOUT.equals(data)) {
            return checkout(cq, bot);
        }
        if (PAY_BACK_TO_CART.equals(data)) {
            return methodFactory.getEditMessageText(
                    cq.getMessage().getChatId(),
                    cq.getMessage().getMessageId(),
                    "Вернитесь в корзину кнопкой ниже.",
                    keyboardFactory.getInlineKeyboard(
                            List.of("🧺 Корзина"),
                            List.of(1),
                            List.of(ORDER_CART_OPEN)
                    )
            );
        }
        return null;
    }

    private BotApiMethod<?> checkout(CallbackQuery cq, CoffeeBot bot) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        User user = userService.getUserByUserId(chatId);
        Cart cart = cartService.getOrCreateActiveCart(user);
        if (cart.getItems().isEmpty()) {
            return methodFactory.getEditMessageText(
                    chatId, messageId,
                    "Корзина пуста 🧺",
                    keyboardFactory.getInlineKeyboard(List.of("Добавить из категорий"), List.of(1), List.of(ORDER_START))
            );
        }

        var preKb = keyboardFactory.getInlineKeyboard(
                List.of("◀️ Назад к корзине"), List.of(1), List.of(ORDER_CART_OPEN)
        );
        var preEdit = methodFactory.getEditMessageText(chatId, messageId, "⏳ Готовим экран оплаты…", preKb);

        java.util.concurrent.CompletableFuture.runAsync(() -> {
            try {
                Order order = orderService.createFromCart(cart);
                Payment payment = paymentService.createPendingPayment(order, PaymentMethod.YOOKASSA);
                payment = paymentService.startYooKassaPayment(payment.getId());

                String text = "🧾 Заказ №" + order.getId() + "\n" +
                        "К оплате: " + order.getTotals().getTotal() + " RUB\n\n" +
                        "Нажмите «Оплатить», чтобы перейти к оплате ЮKassa.";
                var urlKb = keyboardFactory.getUrlKeyboard("💳 Оплатить", payment.getApprovalUrl());
                try {
                    log.info("✅ Generated payment URL: {}", payment.getApprovalUrl());
                    log.info("✅ Keyboard markup JSON: {}",
                            new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(urlKb));
                } catch (Exception ex) {
                    log.warn("❌ Failed to log keyboard markup", ex);
                }
                bot.execute(methodFactory.getEditMessageText(chatId, messageId, text, urlKb));
            } catch (Exception e) {
                log.error("Checkout async failed", e);
                try {
                    bot.execute(methodFactory.getEditMessageText(
                            chatId, messageId,
                            "Не удалось подготовить оплату. Попробуйте ещё раз.",
                            keyboardFactory.getInlineKeyboard(List.of("🧺 Корзина"), List.of(1), List.of(ORDER_CART_OPEN))
                    ));
                } catch (Exception ignore) {}
            }
        });

        return preEdit;
    }


    /** Вспомогательный метод: шлём финальное сообщение (используется из webhook). */
    public void sendSuccessToUser(Long chatId, CoffeeBot bot) {
        try {
            // стикер
            bot.execute(methodFactory.getSendStickerByFileId(chatId, "CAACAgEAAxkBAAETZxBo_JDFl86ah3ZVo7P0jGz7hDnx2gACAwADlSKYTFKBNd7KEqgkNgQ"));
        } catch (TelegramApiException e) {
            log.warn("sticker fail: {}", e.getMessage());
        }
        try {
            bot.execute(methodFactory.getSendMessage(
                    chatId,
                    """
                    🎉 Оплата принята!
                    Ваш заказ оформлен. Бариста уже готовит.

                    Спасибо, что выбрали CoffeeStart ☕️
                    """,
                    null
            ));
        } catch (TelegramApiException e) {
            log.error("send success msg fail", e);
        }
    }
}
