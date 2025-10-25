package com.telegram.tgcoffee.factory;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendSticker;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

@Component
public class MethodFactory {
    public SendMessage getSendMessage(Long chatId,
                                      String text,
                                      ReplyKeyboard keyboard) {
        return SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(keyboard)
                .build();

    }
    public EditMessageText getEditMessageText(Long chatId,
                                              Integer messageId,
                                              String newText,
                                              InlineKeyboardMarkup keyboard) {
        return EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(newText)
                .replyMarkup(keyboard)
                .build();
    }

    public DeleteMessage getDeleteMessage(Long chatId,
                                          Integer messageId) {
        return DeleteMessage.builder()
                .chatId(chatId)
                .messageId(messageId)
                .build();
    }
    public AnswerCallbackQuery getAnswerCallbackQuery(String  callbackQueryId, String text){
        return AnswerCallbackQuery.builder()
                .callbackQueryId(callbackQueryId)
                .text(text)
                .build();
    }
    public EditMessageReplyMarkup getRemoveKeyboard(Long chatId,  Integer messageId)  {
        return EditMessageReplyMarkup.builder()
                .chatId(chatId)
                .messageId(messageId)
                .replyMarkup(null)
                .build();
    }
    public SendSticker getSendStickerByFileId(Long chatId, String fileId) {
        return SendSticker.builder()
                .chatId(chatId)
                .sticker(new InputFile(fileId))
                .build();
    }
}
