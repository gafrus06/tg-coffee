package com.telegram.tgcoffee.factory;


import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@Component
public class KeyboardFactory {
    public InlineKeyboardMarkup getInlineKeyboard(
            List<String> text,
            List<Integer> cfg,
            List<String> data
    ){
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        int index = 0;
        for(Integer rowNumber : cfg){
            List<InlineKeyboardButton> row = new ArrayList<>();
            for (int i = 0; i < rowNumber; i++) {
                InlineKeyboardButton button = new InlineKeyboardButton();
                button.setText(text.get(index));
                button.setCallbackData(data.get(index));
                row.add(button);
                index++;
            }
            keyboard.add(row);
        }
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        keyboardMarkup.setKeyboard(keyboard);
        return keyboardMarkup;
    }

    public InlineKeyboardMarkup getUrlKeyboard(String text, String url) {
        InlineKeyboardButton btn = InlineKeyboardButton.builder()
                .text(text)     // НЕ пустой!
                .url(url)       // ТОЛЬКО url, БЕЗ callbackData
                .build();

        List<List<InlineKeyboardButton>> rows = List.of(List.of(btn));
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }
}
