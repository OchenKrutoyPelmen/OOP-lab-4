package ru.etu.schedulebot.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
public class Lesson {

    private String subject;
    private String dayOfWeekRaw;
    private LocalTime startTime;
    private String endTime;
    private String location;
    private String lecturer;
    private String weekType;

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.valueOf(dayOfWeekRaw.toUpperCase());
    }

    public LocalDateTime getDateTime() {
        return LocalDateTime.of(LocalDate.now(), startTime);
    }

    public String getTime() {
        return startTime + "–" + endTime;
    }
}
