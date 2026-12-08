package ru.etu.schedulebot.utils;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

public class KeyboardFactory {

    public static ReplyKeyboardMarkup getMainMenu() {
        return createKeyboard(List.of(
                List.of("near_lesson", "tomorrow"),
                List.of("day", "all"),
                List.of("Отмена")
        ));
    }

    public static ReplyKeyboardMarkup getDaysMenu() {
        return createKeyboard(List.of(
                List.of("Понедельник", "Вторник", "Среда"),
                List.of("Четверг", "Пятница", "Суббота"),
                List.of("Отмена")
        ));
    }

    public static ReplyKeyboardMarkup getWeeksMenu() {
        return createKeyboard(List.of(
                List.of("Четная", "Нечетная"),
                List.of("Отмена")
        ));
    }

    public static ReplyKeyboardMarkup getCancelMenu() {
        return createKeyboard(List.of(List.of("Отмена")));
    }

    private static ReplyKeyboardMarkup createKeyboard(List<List<String>> rows) {
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        List<KeyboardRow> keyboard = new ArrayList<>();
        for (List<String> rowStrings : rows) {
            KeyboardRow row = new KeyboardRow();
            row.addAll(rowStrings);
            keyboard.add(row);
        }
        markup.setKeyboard(keyboard);
        markup.setResizeKeyboard(true);
        return markup;
    }
}