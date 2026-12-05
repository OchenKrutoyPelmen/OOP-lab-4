package ru.etu.schedulebot.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import ru.etu.schedulebot.dto.DayScheduleDto;
import ru.etu.schedulebot.dto.GroupScheduleDto;
import ru.etu.schedulebot.dto.LessonDto;
import ru.etu.schedulebot.model.Lesson;

import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class LocalScheduleRepository {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Lesson> findByGroup(String group) {
        try {
            ClassPathResource resource = new ClassPathResource("schedule/schedule.json");
            InputStream inputStream = resource.getInputStream();

            Map<String, GroupScheduleDto> allGroups = objectMapper.readValue(
                    inputStream, new TypeReference<Map<String, GroupScheduleDto>>() {});

            GroupScheduleDto groupData = allGroups.get(group);
            if (groupData == null) {
                return List.of();
            }

            List<Lesson> lessons = new ArrayList<>();
            for (Map.Entry<String, DayScheduleDto> dayEntry : groupData.getDays().entrySet()) {
                DayOfWeek dayOfWeek = convertDayNumber(dayEntry.getKey());
                if (dayOfWeek == null) continue;

                for (LessonDto dto : dayEntry.getValue().getLessons()) {
                    lessons.add(toModel(dto, dayOfWeek));
                }
            }
            return lessons;

        } catch (Exception e) {
            System.err.println("Ошибка чтения локального файла расписания: " + e.getMessage());
            return List.of();
        }
    }

    private Lesson toModel(LessonDto dto, DayOfWeek dayOfWeek) {
        String weekType = "1".equals(dto.getWeek()) ? "odd" : "even";
        return new Lesson(
                dto.getSubject(),
                dayOfWeek.name(),
                LocalTime.parse(dto.getStartTime()),
                dto.getEndTime(),
                dto.getRoom(),
                dto.getTeacher(),
                weekType
        );
    }

    private DayOfWeek convertDayNumber(String number) {
        return switch (number) {
            case "0" -> DayOfWeek.MONDAY;
            case "1" -> DayOfWeek.TUESDAY;
            case "2" -> DayOfWeek.WEDNESDAY;
            case "3" -> DayOfWeek.THURSDAY;
            case "4" -> DayOfWeek.FRIDAY;
            case "5" -> DayOfWeek.SATURDAY;
            default -> null;
        };
    }
}