package com.goody.nus.se.gomoku.gomoku.config;

import com.goody.nus.se.gomoku.gomoku.communication.CommunicationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class CommunicationWebSocketConfig implements WebSocketConfigurer {

    private final CommunicationWebSocketHandler communicationWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(communicationWebSocketHandler, "/api/communication/stream")
                .setAllowedOriginPatterns("*");
    }
}
