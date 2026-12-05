package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TomorrowCommand {

    private final ScheduleService scheduleService;

    public String execute(String group) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (tomorrow.getDayOfWeek() == DayOfWeek.SUNDAY) {
            tomorrow = tomorrow.plusDays(1);
        }

        DayOfWeek dayOfWeek = tomorrow.getDayOfWeek();
        int weekNumber = tomorrow.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        String weekType = (weekNumber % 2 == 0) ? "even" : "odd";

        List<Lesson> lessons = scheduleService.getLessonsByDay(group, dayOfWeek, weekType);

        if (lessons.isEmpty()) {
            return "На " + tomorrow + " (" + getRussianDay(dayOfWeek) + ", " + (weekType.equals("even") ? "четная" : "нечетная") + " неделя) занятий нет.";
        }

        StringBuilder sb = new StringBuilder("Расписание на " + tomorrow + " (" + getRussianDay(dayOfWeek) + ", " + (weekType.equals("even") ? "четная" : "нечетная") + " неделя):\n\n");
        for (Lesson l : lessons) {
            sb.append(l.getTime()).append(" — ").append(l.getSubject());
            if (l.getLocation() != null && !l.getLocation().isEmpty()) {
                sb.append(" (").append(l.getLocation()).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String getRussianDay(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Понедельник";
            case TUESDAY -> "Вторник";
            case WEDNESDAY -> "Среда";
            case THURSDAY -> "Четверг";
            case FRIDAY -> "Пятница";
            case SATURDAY -> "Суббота";
            case SUNDAY -> "Воскресенье";
        };
    }
}