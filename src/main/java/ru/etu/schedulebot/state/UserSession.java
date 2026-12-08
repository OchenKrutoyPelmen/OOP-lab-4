package ru.etu.schedulebot.state;

import lombok.Data;

@Data
public class UserSession {
    private UserState state = UserState.IDLE;
    private String tempDay;
    private String tempWeek;
}