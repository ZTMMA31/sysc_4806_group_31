package com.github.ztmma31.cpm.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Spring's broker sends messages addressed to /topic STOMP destinations to clients
        // that are subscribed to those destinations (e.g. /topic/projects)
        config.enableSimpleBroker("/topic");
        // Messages clients send to /app STOMP destinations are routed to server handlers annotated with @MessageMapping
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Clients establish the WebSocket connection at the /ws HTTP/HTTPS endpoint. See the websocket.js file.
        registry.addEndpoint("/ws");
    }
}
