package ru.etu.schedulebot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LessonDto {

    @JsonProperty("subject")
    private String subject;

    @JsonProperty("day_of_week")
    private String dayOfWeek;

    @JsonProperty("start_at")
    private String startAt;

    @JsonProperty("end_at")
    private String endAt;

    @JsonProperty("location")
    private String location;

    @JsonProperty("lecturer")
    private String lecturer;

    @JsonProperty("week_type")
    private String weekType;
}