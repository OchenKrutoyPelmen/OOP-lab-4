package ru.etu.schedulebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.command.*;
import ru.etu.schedulebot.model.BotResponse;
import ru.etu.schedulebot.state.UserSession;
import ru.etu.schedulebot.state.UserState;
import ru.etu.schedulebot.utils.KeyboardFactory;

import java.time.DayOfWeek;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CommandDispatcher {

    private final NearLessonCommand nearLesson;
    private final DayScheduleCommand daySchedule;
    private final TomorrowCommand tomorrow;
    private final WeekScheduleCommand weekSchedule;
    private final UserStateService stateService;

    public BotResponse dispatch(long chatId, String text) {
        // Если пользователь нажал "Отмена" - сбрасываем состояние
        if (text.equalsIgnoreCase("Отмена") || text.equalsIgnoreCase("/start")) {
            stateService.reset(chatId);
            return new BotResponse("Главное меню. Выберите команду:", KeyboardFactory.getMainMenu());
        }

        UserSession session = stateService.getSession(chatId);

        // Если мы в процессе диалога (состояние не IDLE)
        if (session.getState() != UserState.IDLE) {
            return handleState(chatId, session, text);
        }

        // Если состояние IDLE, обрабатываем команды
        return handleCommand(chatId, text.toLowerCase(Locale.ROOT));
    }

    private BotResponse handleCommand(long chatId, String command) {
        switch (command) {
            case "near_lesson" -> {
                stateService.updateState(chatId, UserState.WAITING_NEAR_GROUP);
                return new BotResponse("Введите номер группы:", KeyboardFactory.getCancelMenu());
            }
            case "tomorrow" -> {
                stateService.updateState(chatId, UserState.WAITING_TOMORROW_GROUP);
                return new BotResponse("Введите номер группы:", KeyboardFactory.getCancelMenu());
            }
            case "day" -> {
                stateService.updateState(chatId, UserState.WAITING_DAY_DAY);
                return new BotResponse("Выберите день недели:", KeyboardFactory.getDaysMenu());
            }
            case "all" -> {
                stateService.updateState(chatId, UserState.WAITING_ALL_WEEK);
                return new BotResponse("Выберите четность недели:", KeyboardFactory.getWeeksMenu());
            }
            default -> {
                return new BotResponse("Неизвестная команда. Воспользуйтесь меню ниже.", KeyboardFactory.getMainMenu());
            }
        }
    }

    private BotResponse handleState(long chatId, UserSession session, String text) {
        switch (session.getState()) {
            case WAITING_NEAR_GROUP -> {
                stateService.reset(chatId);
                return new BotResponse(nearLesson.execute(text), KeyboardFactory.getMainMenu());
            }
            case WAITING_TOMORROW_GROUP -> {
                stateService.reset(chatId);
                return new BotResponse(tomorrow.execute(text), KeyboardFactory.getMainMenu());
            }
            case WAITING_DAY_DAY -> {
                String englishDay = convertRussianDayToEnglish(text);
                if (englishDay == null) {
                    return new BotResponse("Неверный день. Выберите из кнопок.", KeyboardFactory.getDaysMenu());
                }
                session.setTempDay(englishDay);
                stateService.updateState(chatId, UserState.WAITING_DAY_WEEK);
                return new BotResponse("Выберите четность недели:", KeyboardFactory.getWeeksMenu());
            }
            case WAITING_DAY_WEEK -> {
                String week = convertRussianWeekToEnglish(text);
                if (week == null) {
                    return new BotResponse("Неверная четность. Выберите из кнопок.", KeyboardFactory.getWeeksMenu());
                }
                session.setTempWeek(week);
                stateService.updateState(chatId, UserState.WAITING_DAY_GROUP);
                return new BotResponse("Введите номер группы:", KeyboardFactory.getCancelMenu());
            }
            case WAITING_DAY_GROUP -> {
                String result = daySchedule.execute(session.getTempDay(), session.getTempWeek(), text);
                stateService.reset(chatId);
                return new BotResponse(result, KeyboardFactory.getMainMenu());
            }
            case WAITING_ALL_WEEK -> {
                String week = convertRussianWeekToEnglish(text);
                if (week == null) {
                    return new BotResponse("Неверная четность. Выберите из кнопок.", KeyboardFactory.getWeeksMenu());
                }
                session.setTempWeek(week);
                stateService.updateState(chatId, UserState.WAITING_ALL_GROUP);
                return new BotResponse("Введите номер группы:", KeyboardFactory.getCancelMenu());
            }
            case WAITING_ALL_GROUP -> {
                String result = weekSchedule.execute(session.getTempWeek(), text);
                stateService.reset(chatId);
                return new BotResponse(result, KeyboardFactory.getMainMenu());
            }
            default -> {
                stateService.reset(chatId);
                return new BotResponse("Что-то пошло не так. Сброс.", KeyboardFactory.getMainMenu());
            }
        }
    }

    private String convertRussianDayToEnglish(String russianDay) {
        return switch (russianDay.toLowerCase()) {
            case "понедельник" -> "monday";
            case "вторник" -> "tuesday";
            case "среда" -> "wednesday";
            case "четверг" -> "thursday";
            case "пятница" -> "friday";
            case "суббота" -> "saturday";
            default -> null;
        };
    }

    private String convertRussianWeekToEnglish(String russianWeek) {
        return switch (russianWeek.toLowerCase()) {
            case "четная" -> "even";
            case "нечетная" -> "odd";
            default -> null;
        };
    }
}