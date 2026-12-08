package ru.etu.schedulebot.state;

public enum UserState {
    IDLE,
    WAITING_NEAR_GROUP,
    WAITING_TOMORROW_GROUP,
    WAITING_DAY_DAY,
    WAITING_DAY_WEEK,
    WAITING_DAY_GROUP,
    WAITING_ALL_WEEK,
    WAITING_ALL_GROUP
}