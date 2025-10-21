package com.goody.nus.se.gomoku.gomoku.communication;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tracks active WebSocket sessions per room and exposes simple counters for presence features.
 */
@Component
public class CommunicationRoomRegistry {

public static final class Participant {
    private final String roomId;
    private final String playerId;

    Participant(String roomId, String playerId) {
        this.roomId = roomId;
        this.playerId = playerId;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getPlayerId() {
        return playerId;
    }
}

    private final Map<String, Map<String, WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final Map<String, Participant> sessionDirectory = new ConcurrentHashMap<>();
    private final AtomicInteger totalConnections = new AtomicInteger();

    public void register(String roomId, String playerId, WebSocketSession session) {
        rooms.computeIfAbsent(roomId, key -> new ConcurrentHashMap<>()).put(session.getId(), session);
        sessionDirectory.put(session.getId(), new Participant(roomId, playerId));
        totalConnections.incrementAndGet();
    }

    public Optional<Participant> unregister(WebSocketSession session) {
        Participant info = sessionDirectory.remove(session.getId());
        if (info == null) {
            return Optional.empty();
        }

        Map<String, WebSocketSession> roomSessions = rooms.get(info.getRoomId());
        if (roomSessions != null) {
            roomSessions.remove(session.getId());
            if (roomSessions.isEmpty()) {
                rooms.remove(info.getRoomId());
            }
        }
        totalConnections.updateAndGet(value -> Math.max(0, value - 1));
        return Optional.of(info);
    }

    public Collection<WebSocketSession> getSessions(String roomId) {
        Map<String, WebSocketSession> roomSessions = rooms.get(roomId);
        if (roomSessions == null) {
            return Collections.emptyList();
        }
        return roomSessions.values();
    }

    public int getTotalConnections() {
        return totalConnections.get();
    }
}
