package ru.etu.schedulebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.command.*;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CommandDispatcher {

    private final NearLessonCommand nearLesson;
    private final DayScheduleCommand daySchedule;
    private final TomorrowCommand tomorrow;
    private final WeekScheduleCommand weekSchedule;

    public String dispatch(long chatId, String rawText) {
        String[] parts = rawText.trim().split("\\s+");
        String command = parts[0].toLowerCase(Locale.ROOT);

        try {
            return switch (command) {
                case "/start" -> "Привет! Я бот расписания ЛЭТИ.\n" +
                        "Доступные команды:\n" +
                        "near_lesson <номер_группы>\n" +
                        "day <monday|...|sunday> <even|odd> <номер_группы>\n" +
                        "tomorrow <номер_группы>\n" +
                        "all <even|odd> <номер_группы>";
                case "near_lesson" -> {
                    requireArgs(parts, 2);
                    yield nearLesson.execute(parts[1]);
                }
                case "day" -> {
                    requireArgs(parts, 4);
                    yield daySchedule.execute(parts[1], parts[2], parts[3]);
                }
                case "tomorrow" -> {
                    requireArgs(parts, 2);
                    yield tomorrow.execute(parts[1]);
                }
                case "all" -> {
                    requireArgs(parts, 3);
                    yield weekSchedule.execute(parts[1], parts[2]);
                }
                default -> "Неизвестная команда. Напишите /start для списка команд.";
            };
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage();
        } catch (Exception e) {
            return "Не удалось получить расписание. Попробуйте позже.";
        }
    }

    private void requireArgs(String[] parts, int expected) {
        if (parts.length < expected) {
            throw new IllegalArgumentException("Недостаточно аргументов.");
        }
    }
}