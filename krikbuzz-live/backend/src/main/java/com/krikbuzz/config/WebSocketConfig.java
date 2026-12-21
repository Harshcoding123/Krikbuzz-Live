package com.krikbuzz.config;

import com.krikbuzz.websocket.BallWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final BallWebSocketHandler handler;
    public WebSocketConfig(BallWebSocketHandler handler){this.handler=handler;}
    @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){
        registry.addHandler(handler,"/ws").setAllowedOrigins("*");
    }
}
