package ru.etu.schedulebot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleResponseDto {
    private Map<String, GroupScheduleDto> schedule;
}