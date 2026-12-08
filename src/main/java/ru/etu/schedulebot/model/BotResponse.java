package ru.etu.schedulebot.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;

public record BotResponse(String text, ReplyKeyboardMarkup keyboard) {
    public BotResponse(String text) {
        this(text, null);
    }
}