package ru.etu.schedulebot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DayScheduleDto {
    private String name;
    private List<LessonDto> lessons;
}