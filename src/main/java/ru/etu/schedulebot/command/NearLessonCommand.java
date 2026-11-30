package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NearLessonCommand {

    private final ScheduleService scheduleService;

    public String execute(String group) {
        LocalDate today = LocalDate.now();
        List<Lesson> lessons = scheduleService.getLessons(group, today, today.plusDays(7));
        LocalDateTime now = LocalDateTime.now();

        Optional<Lesson> nearest = lessons.stream()
                .filter(l -> l.getDateTime().isAfter(now))
                .min(Comparator.comparing(Lesson::getDateTime));

        if (nearest.isEmpty()) {
            return "В ближайшие 7 дней занятий не найдено.";
        }
        Lesson l = nearest.get();
        return String.format("Ближайшее занятие:\n%s — %s\nАудитория: %s\nПреподаватель: %s",
                l.getDateTime().toLocalDate(), l.getSubject(), l.getLocation(), l.getLecturer());
    }
}