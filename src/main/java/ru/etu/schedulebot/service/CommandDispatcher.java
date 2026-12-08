package ru.etu.schedulebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.command.*;

import java.util.Locale;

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
                        "Выберите команду на клавиатуре или введите её вручную.\n" +
                        "Не забудьте указать номер группы!\n\n" +
                        "Примеры:\n" +
                        "near_lesson 5352\n" +
                        "day monday even 5352\n" +
                        "tomorrow 5352\n" +
                        "all odd 5352";

                case "near_lesson" -> {
                    if (parts.length < 2) yield "Пожалуйста, допишите номер группы. Пример: near_lesson 5352";
                    yield nearLesson.execute(parts[1]);
                }
                case "day" -> {
                    if (parts.length < 4) yield "Пожалуйста, укажите день, четность и группу. Пример: day monday even 5352";
                    yield daySchedule.execute(parts[1], parts[2], parts[3]);
                }
                case "tomorrow" -> {
                    if (parts.length < 2) yield "Пожалуйста, допишите номер группы. Пример: tomorrow 5352";
                    yield tomorrow.execute(parts[1]);
                }
                case "all" -> {
                    if (parts.length < 3) yield "Пожалуйста, укажите четность и группу. Пример: all odd 5352";
                    yield weekSchedule.execute(parts[1], parts[2]);
                }
                default -> "Неизвестная команда. Напишите /start для списка команд.";
            };
        } catch (IllegalArgumentException e) {
            return "Ошибка ввода: " + e.getMessage();
        } catch (Exception e) {
            return "Произошла ошибка при получении расписания.";
        }
    }
}