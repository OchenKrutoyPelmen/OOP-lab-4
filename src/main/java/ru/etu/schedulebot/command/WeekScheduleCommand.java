package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.utils.DayUtils;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WeekScheduleCommand {

    private final ScheduleService scheduleService;

    public String execute(String weekType, String group) {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        List<Lesson> lessons = scheduleService.getLessonsByWeekType(group, monday, weekType);

        String russianWeek = weekType.equalsIgnoreCase("even") ? "четная" : "нечетная";

        if (lessons.isEmpty()) {
            return "На " + russianWeek + " неделю занятий нет.";
        }

        Map<DayOfWeek, List<Lesson>> byDay = lessons.stream()
                .collect(Collectors.groupingBy(Lesson::getDayOfWeek));

        StringBuilder sb = new StringBuilder("Расписание на " + russianWeek + " неделю:\n\n");
        for (DayOfWeek day : DayOfWeek.values()) {
            List<Lesson> dayLessons = byDay.getOrDefault(day, List.of());
            if (dayLessons.isEmpty()) continue;

            String dayName = DayUtils.getRussianDay(day);
            sb.append(dayName).append(":\n");
            for (Lesson l : dayLessons) {
                sb.append("  ").append(l.getTime()).append(" — ").append(l.getSubject());
                if (l.getLocation() != null && !l.getLocation().isEmpty()) {
                    sb.append(" (").append(l.getLocation()).append(")");
                }
                sb.append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}