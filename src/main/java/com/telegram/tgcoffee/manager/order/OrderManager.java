package com.telegram.tgcoffee.manager.order;

import com.telegram.tgcoffee.bot.CoffeeBot;
import com.telegram.tgcoffee.entity.MenuItem;
import com.telegram.tgcoffee.entity.User;
import com.telegram.tgcoffee.entity.Variant;
import com.telegram.tgcoffee.factory.KeyboardFactory;
import com.telegram.tgcoffee.factory.MethodFactory;
import com.telegram.tgcoffee.manager.AbstractManager;
import com.telegram.tgcoffee.repository.CategoryRepository;
import com.telegram.tgcoffee.repository.MenuItemRepository;
import com.telegram.tgcoffee.repository.VariantRepository;
import com.telegram.tgcoffee.service.CartServiceImpl;
import com.telegram.tgcoffee.service.UserServiceImpl;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;

import static com.telegram.tgcoffee.data.CallbackData.*;

/**
 * Мастер заказа:
 *  - категории → позиции → варианты → добавление в корзину → просмотр корзины
 * Anti-flicker: все шаги делаются через EditMessageText + мгновенный AnswerCallbackQuery.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderManager extends AbstractManager {

    private final UserServiceImpl userService;
    private final CategoryRepository categoryRepo;
    private final MenuItemRepository itemRepo;
    private final VariantRepository variantRepo;
    private final CartServiceImpl cartService;
    private final MethodFactory methodFactory;
    private final KeyboardFactory keyboardFactory;

    // команды текстом тут не используются
    @Override public BotApiMethod<?> answerCommand(Message message, CoffeeBot bot) { return null; }
    @Override public BotApiMethod<?> answerMessage(Message message, CoffeeBot bot) { return null; }

    @Override
    public BotApiMethod<?> answerCallbackQuery(CallbackQuery cq, CoffeeBot bot) {
        final String data = cq.getData();

        // 1) моментальный ACK — гасим спиннер и не даём повторно нажать старую кнопку
        try {
            bot.execute(methodFactory.getAnswerCallbackQuery(cq.getId(), ""));
        } catch (TelegramApiException e) {
            log.warn("Failed to ACK callback: {}", e.getMessage());
        }

        // 2) роутинг по шагам мастера
        if (ORDER_START_OPEN_FROM_MENU.equals(data) || ORDER_START.equals(data)) {
            return showCategories(cq);
        }
        if (data.startsWith(ORDER_CAT_PREFIX)) {
            long catId = parseId(data, ORDER_CAT_PREFIX);
            return showItems(cq, catId);
        }
        if (data.startsWith(ORDER_ITEM_PREFIX)) {
            long itemId = parseId(data, ORDER_ITEM_PREFIX);
            return showVariantsOrAddDefault(cq, itemId);
        }
        if (data.startsWith(ORDER_VAR_PREFIX)) {
            String tail = data.substring(ORDER_VAR_PREFIX.length()); // {variantId}  |  none|{itemId}
            return addChosenVariant(cq, tail);
        }
        if (ORDER_CART_OPEN.equals(data)) {
            return showCart(cq);
        }
        return null;
    }

    // ===========================
    // Шаги мастера (все через EditMessageText)
    // ===========================

    private BotApiMethod<?> showCategories(CallbackQuery cq) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        var categories = categoryRepo.findAllByIsActiveTrueOrderByCategoryIdAsc();
        if (categories.isEmpty()) {
            return methodFactory.getEditMessageText(chatId, messageId, "Категории пока пустые ☹️", null);
        }

        List<String> labels = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        List<String> data = new ArrayList<>();
        categories.forEach(c -> {
            labels.add("📂 " + c.getCategoryName());
            cols.add(1);
            data.add(ORDER_CAT_PREFIX + c.getCategoryId());
        });
        labels.add("🧺 Корзина"); cols.add(1); data.add(ORDER_CART_OPEN);

        return methodFactory.getEditMessageText(
                chatId, messageId,
                "Выберите категорию:",
                keyboardFactory.getInlineKeyboard(labels, cols, data)
        );
    }

    private BotApiMethod<?> showItems(CallbackQuery cq, long categoryId) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        var category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        var items = itemRepo.findAllByCategoryAndIsActiveTrueOrderByIdAsc(category);

        if (items.isEmpty()) {
            return methodFactory.getEditMessageText(chatId, messageId, "В этой категории пока пусто ☹️", null);
        }

        List<String> labels = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        List<String> data = new ArrayList<>();
        items.forEach(it -> {
            labels.add("• " + it.getName());
            cols.add(1);
            data.add(ORDER_ITEM_PREFIX + it.getId());
        });
        labels.add("◀️ Назад к категориям"); cols.add(1); data.add(ORDER_START);

        return methodFactory.getEditMessageText(
                chatId, messageId,
                "Категория: " + category.getCategoryName() + "\nВыберите позицию:",
                keyboardFactory.getInlineKeyboard(labels, cols, data)
        );
    }

    private BotApiMethod<?> showVariantsOrAddDefault(CallbackQuery cq, long itemId) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        var item = itemRepo.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));
        var variants = variantRepo.findAllByMenuItemOrderByIdAsc(item);

        if (variants.isEmpty()) {
            User user = userService.getUserByUserId(chatId);
            var cart = cartService.getOrCreateActiveCart(user);
            cartService.addItem(cart, item, null, 1);

            return methodFactory.getEditMessageText(
                    chatId, messageId,
                    "✅ Добавлено: " + item.getName() + "\nЧто дальше?",
                    keyboardFactory.getInlineKeyboard(
                            List.of("➕ Добавить ещё", "🧺 Перейти в корзину"),
                            List.of(1, 1),
                            List.of(ORDER_CAT_PREFIX + item.getCategory().getCategoryId(), ORDER_CART_OPEN)
                    )
            );
        }

        List<String> labels = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        List<String> data = new ArrayList<>();
        variants.forEach(v -> {
            String label = v.getName();
            if (v.getVolumeMl() != null) label += " • " + v.getVolumeMl() + " мл";
            labels.add(label); cols.add(1); data.add(ORDER_VAR_PREFIX + v.getId());
        });
        labels.add("Без варианта"); cols.add(1); data.add(ORDER_VAR_PREFIX + "none|" + item.getId());
        labels.add("◀️ Назад к позициям"); cols.add(1); data.add(ORDER_CAT_PREFIX + item.getCategory().getCategoryId());

        return methodFactory.getEditMessageText(
                chatId, messageId,
                "Выберите вариант: " + item.getName(),
                keyboardFactory.getInlineKeyboard(labels, cols, data)
        );
    }

    private BotApiMethod<?> addChosenVariant(CallbackQuery cq, String tail) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        Variant variant = null;
        MenuItem item;

        if (tail.startsWith("none|")) {
            long itemId = Long.parseLong(tail.split("\\|")[1]);
            item = itemRepo.findById(itemId).orElseThrow(() -> new NotFoundException("Item not found"));
        } else {
            long varId = Long.parseLong(tail);
            variant = variantRepo.findById(varId).orElseThrow(() -> new NotFoundException("Variant not found"));
            item = variant.getMenuItem();
        }

        User user = userService.getUserByUserId(chatId);
        var cart = cartService.getOrCreateActiveCart(user);
        cartService.addItem(cart, item, variant, 1);

        return methodFactory.getEditMessageText(
                chatId, messageId,
                "✅ Добавлено: " + item.getName() + (variant != null ? " — " + variant.getName() : "") + "\nЧто дальше?",
                keyboardFactory.getInlineKeyboard(
                        List.of("➕ Добавить ещё", "🧺 Перейти в корзину"),
                        List.of(1, 1),
                        List.of(ORDER_CAT_PREFIX + item.getCategory().getCategoryId(), ORDER_CART_OPEN)
                )
        );
    }

    private BotApiMethod<?> showCart(CallbackQuery cq) {
        Long chatId = cq.getMessage().getChatId();
        Integer messageId = cq.getMessage().getMessageId();

        User user = userService.getUserByUserId(chatId);
        var cart = cartService.getOrCreateActiveCart(user);

        if (cart.getItems().isEmpty()) {
            return methodFactory.getEditMessageText(
                    chatId, messageId,
                    "Ваша корзина пуста 🧺",
                    keyboardFactory.getInlineKeyboard(
                            List.of("Добавить из категорий"), List.of(1), List.of(ORDER_START)
                    )
            );
        }

        StringBuilder sb = new StringBuilder("🧺 Корзина:\n\n");
        cart.getItems().forEach(ci -> {
            sb.append("• ").append(ci.getMenuItem().getName());
            if (ci.getVariant() != null) sb.append(" (").append(ci.getVariant().getName()).append(")");
            sb.append(" x").append(ci.getQty()).append(" — ").append(ci.getLinePrice()).append("\n");
        });
        sb.append("\nИтого: ").append(cart.getTotals().getTotal())
                .append("\n\nДля отмены заказа — /cancel");

        return methodFactory.getEditMessageText(
                chatId, messageId,
                sb.toString(),
                keyboardFactory.getInlineKeyboard(
                        List.of("Добавить ещё", "Оформить (в разработке)"),
                        List.of(1, 1),
                        List.of(ORDER_START, ORDER_CHECKOUT)
                )
        );
    }

    // ===========================
    // Публичные хендлеры
    // ===========================

    /** Обработчик /cancel — закрывает активную корзину и даёт ответ отдельным сообщением. */
    public BotApiMethod<?> cancelOrder(Message message) {
        Long chatId = message.getChatId();
        User user = userService.getUserByUserId(chatId);
        cartService.cancelActiveCart(user);
        return methodFactory.getSendMessage(
                chatId,
                "❌ Заказ отменён. Можем начать заново: нажми «☕️ Сделать заказ» в меню.",
                null
        );
    }

    // ===========================
    // Утилиты
    // ===========================

    private long parseId(String data, String prefix) {
        return Long.parseLong(data.substring(prefix.length()));
    }
}
