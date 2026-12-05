package ru.etu.schedulebot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.etu.schedulebot.model.Lesson;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final LocalScheduleRepository localRepository;

    public List<Lesson> getLessons(String group, LocalDate start, LocalDate end) {
        return localRepository.findByGroup(group);
    }

    public List<Lesson> getLessonsByDay(String group, DayOfWeek day, String weekType) {
        return localRepository.findByGroup(group).stream()
                .filter(l -> l.getDayOfWeek() == day)
                .filter(l -> l.getWeekType().equalsIgnoreCase(normalizeWeekType(weekType)))
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .distinct()
                .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsByWeekType(String group, LocalDate monday, String weekType) {
        return localRepository.findByGroup(group).stream()
                .filter(l -> l.getWeekType().equalsIgnoreCase(normalizeWeekType(weekType)))
                .sorted(Comparator.comparing(Lesson::getDateTime))
                .distinct()
                .collect(Collectors.toList());
    }

    private String normalizeWeekType(String weekType) {
        return weekType.equalsIgnoreCase("even") ? "even" : "odd";
    }
}