package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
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
        return format(lessons, day + " (" + weekType + ")");
    }

    private String format(List<Lesson> lessons, String title) {
        if (lessons.isEmpty()) {
            return "На " + title + " занятий нет.";
        }
        StringBuilder sb = new StringBuilder("Расписание на " + title + ":\n\n");
        for (Lesson l : lessons) {
            sb.append(l.getTime()).append(" — ").append(l.getSubject())
                    .append(" (").append(l.getLocation()).append(")\n");
        }
        return sb.toString();
    }
}
