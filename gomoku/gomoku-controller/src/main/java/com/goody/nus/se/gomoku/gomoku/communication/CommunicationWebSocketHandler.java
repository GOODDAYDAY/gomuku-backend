package com.goody.nus.se.gomoku.gomoku.communication;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Collection;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommunicationWebSocketHandler extends TextWebSocketHandler {

    private static final String ATTR_ROOM_ID = "roomId";
    private static final String ATTR_PLAYER_ID = "playerId";

    private final CommunicationRoomRegistry roomRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        MultiValueMap<String, String> params = extractQueryParams(session.getUri());
        String roomId = params.getFirst("roomId");
        String playerId = params.getFirst("playerId");

        if (roomId == null || playerId == null) {
            log.warn("Rejecting websocket connection due to missing roomId or playerId");
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        session.getAttributes().put(ATTR_ROOM_ID, roomId);
        session.getAttributes().put(ATTR_PLAYER_ID, playerId);
        roomRegistry.register(roomId, playerId, session);
        log.info("Player {} connected to communication room {}", playerId, roomId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode root;
        try {
            root = objectMapper.readTree(message.getPayload());
        } catch (IOException ex) {
            log.warn("Failed to parse communication payload: {}", message.getPayload(), ex);
            return;
        }

        String roomId = (String) session.getAttributes().get(ATTR_ROOM_ID);
        String playerId = (String) session.getAttributes().get(ATTR_PLAYER_ID);
        if (roomId == null || playerId == null) {
            log.warn("Session missing metadata, closing connection");
            session.close(CloseStatus.PROTOCOL_ERROR);
            return;
        }

        String type = root.path("type").asText(null);
        if (type == null || type.isBlank()) {
            log.debug("Ignoring communication message without type");
            return;
        }

        if (Objects.equals(type, "heartbeat")) {
            // Heartbeats are used only to keep the connection alive; no broadcasting required.
            return;
        }

        ObjectNode outbound = objectMapper.createObjectNode();
        outbound.put("type", type);
        outbound.put("roomId", roomId);
        outbound.put("senderId", playerId);
        outbound.put("sentAt", root.path("sentAt").asLong(System.currentTimeMillis()));

        JsonNode payloadNode = root.path("payload");
        if (!payloadNode.isMissingNode()) {
            outbound.set("payload", payloadNode);
        }

        broadcast(roomId, outbound);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        roomRegistry.unregister(session).ifPresent(info -> {
            log.info("Player {} disconnected from communication room {}", info.getPlayerId(), info.getRoomId());
            ObjectNode outbound = objectMapper.createObjectNode();
            outbound.put("type", "bye");
            outbound.put("roomId", info.getRoomId());
            outbound.put("senderId", info.getPlayerId());
            outbound.put("sentAt", System.currentTimeMillis());
            broadcast(info.getRoomId(), outbound);
        });
    }

    private void broadcast(String roomId, ObjectNode message) {
        Collection<WebSocketSession> sessions = roomRegistry.getSessions(roomId);
        if (sessions.isEmpty()) {
            return;
        }

        String json;
        try {
            json = objectMapper.writeValueAsString(message);
        } catch (IOException ex) {
            log.warn("Failed to serialise communication payload", ex);
            return;
        }

        TextMessage textMessage = new TextMessage(json);
        for (WebSocketSession target : sessions) {
            if (!target.isOpen()) {
                continue;
            }
            try {
                target.sendMessage(textMessage);
            } catch (IOException ex) {
                log.warn("Failed to send communication message to session {}", target.getId(), ex);
            }
        }
    }

    private MultiValueMap<String, String> extractQueryParams(URI uri) {
        if (uri == null) {
            return UriComponentsBuilder.newInstance().build().getQueryParams();
        }
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams();
    }
}
