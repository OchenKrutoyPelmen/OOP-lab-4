package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.DayOfWeek;
import java.time.LocalDate;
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
        List<Lesson> lessons = scheduleService.getLessons(group, tomorrow, tomorrow);
        if (lessons.isEmpty()) {
            return "На " + tomorrow + " занятий нет.";
        }
        StringBuilder sb = new StringBuilder("Расписание на " + tomorrow + ":\n\n");
        for (Lesson l : lessons) {
            sb.append(l.getTime()).append(" — ").append(l.getSubject())
                    .append(" (").append(l.getLocation()).append(")\n");
        }
        return sb.toString();
    }
}