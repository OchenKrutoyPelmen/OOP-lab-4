package ru.etu.schedulebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.client.EtuApiClient;
import ru.etu.schedulebot.model.Lesson;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final EtuApiClient apiClient;

    @Cacheable(value = "schedule", key = "#group + ':' + #start + ':' + #end")
    public List<Lesson> getLessons(String group, LocalDate start, LocalDate end) {
        return apiClient.fetchSchedule(group, start, end).stream()
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsByDay(String group, DayOfWeek day, String weekType) {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        return getLessons(group, monday, monday.plusDays(6)).stream()
                .filter(l -> l.getDayOfWeek() == day)
                .filter(l -> l.getWeekType().equalsIgnoreCase(normalizeWeekType(weekType)))
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsByWeekType(String group, LocalDate monday, String weekType) {
        return getLessons(group, monday, monday.plusDays(6)).stream()
                .filter(l -> l.getWeekType().equalsIgnoreCase(normalizeWeekType(weekType)))
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .collect(Collectors.toList());
    }

    private String normalizeWeekType(String weekType) {
        return weekType.equalsIgnoreCase("even") ? "enumerator" : "denumerator";
    }
}