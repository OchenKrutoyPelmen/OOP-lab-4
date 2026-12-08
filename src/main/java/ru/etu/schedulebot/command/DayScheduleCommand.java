package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.utils.DayUtils;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.DayOfWeek;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DayScheduleCommand {

    private final ScheduleService scheduleService;

    public String execute(String dayStr, String weekType, String group) {
        DayOfWeek day = DayOfWeek.valueOf(dayStr.toUpperCase());
        List<Lesson> lessons = scheduleService.getLessonsByDay(group, day, weekType);

        String russianDay = DayUtils.getRussianDay(day);
        String russianWeek = weekType.equalsIgnoreCase("even") ? "четная" : "нечетная";

        if (lessons.isEmpty()) {
            return "На " + russianDay + " (" + russianWeek + " неделя) занятий нет.";
        }

        StringBuilder sb = new StringBuilder("Расписание на " + russianDay + " (" + russianWeek + " неделя):\n\n");
        for (Lesson l : lessons) {
            sb.append(l.getTime()).append(" — ").append(l.getSubject());
            if (l.getLocation() != null && !l.getLocation().isEmpty()) {
                sb.append(" (").append(l.getLocation()).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}