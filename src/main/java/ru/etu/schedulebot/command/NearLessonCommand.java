package ru.etu.schedulebot.command;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.etu.schedulebot.model.Lesson;
import ru.etu.schedulebot.service.ScheduleService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NearLessonCommand {

    private final ScheduleService scheduleService;

    public String execute(String group) {
        List<Lesson> lessons = scheduleService.getLessons(group, LocalDate.now(), LocalDate.now().plusDays(7));

        if (lessons.isEmpty()) {
            return "Для группы " + group + " нет данных в файле.";
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nearestDateTime = null;
        Lesson nearestLesson = null;

        for (Lesson lesson : lessons) {
            LocalDate date = now.toLocalDate();
            while (date.getDayOfWeek() != lesson.getDayOfWeek()) {
                date = date.plusDays(1);
            }

            LocalDateTime lessonDateTime = LocalDateTime.of(date, lesson.getStartTime());
            if (lessonDateTime.isBefore(now)) {
                lessonDateTime = lessonDateTime.plusWeeks(1);
            }

            if (nearestDateTime == null || lessonDateTime.isBefore(nearestDateTime)) {
                nearestDateTime = lessonDateTime;
                nearestLesson = lesson;
            }
        }

        if (nearestLesson == null) {
            return "В ближайшие 7 дней занятий не найдено.";
        }

        return String.format("Ближайшее занятие:\nДата: %s\nВремя: %s\nПредмет: %s\nАудитория: %s\nПреподаватель: %s",
                nearestDateTime.toLocalDate(),
                nearestLesson.getTime(),
                nearestLesson.getSubject(),
                nearestLesson.getLocation().isEmpty() ? "не указана" : nearestLesson.getLocation(),
                nearestLesson.getLecturer().isEmpty() ? "не указан" : nearestLesson.getLecturer());
    }
}