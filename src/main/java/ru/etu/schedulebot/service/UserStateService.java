package ru.etu.schedulebot.service;

import org.springframework.stereotype.Service;
import ru.etu.schedulebot.state.UserSession;
import ru.etu.schedulebot.state.UserState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserStateService {
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    public UserSession getSession(long chatId) {
        return sessions.computeIfAbsent(chatId, k -> new UserSession());
    }

    public void updateState(long chatId, UserState state) {
        getSession(chatId).setState(state);
    }

    public void reset(long chatId) {
        sessions.put(chatId, new UserSession());
    }
}