package ru.etu.schedulebot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LessonDto {

    @JsonProperty("name")
    private String subject;

    @JsonProperty("start_time")
    private String startTime;

    @JsonProperty("end_time")
    private String endTime;

    @JsonProperty("room")
    private String room;

    @JsonProperty("teacher")
    private String teacher;

    @JsonProperty("week")
    private String week;
}