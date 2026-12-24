package com.example.orderservice.infrastructure.websocket;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderEventPublisherPort;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.presentation.dto.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/** Quản lý kết nối WebSocket của Chủ cửa hàng theo storeId và đẩy sự kiện đơn hàng realtime. */
@Slf4j
@Component
@RequiredArgsConstructor
public class MerchantOrderWebSocketHandler extends TextWebSocketHandler implements OrderEventPublisherPort {

    private static final String ATTR_STORE_ID = "storeId";
    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT_BYTES = 512 * 1024;

    private final CatalogClientPort catalogClient;
    private final ObjectMapper objectMapper;
    private final Map<Long, Set<WebSocketSession>> storeSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession rawSession) throws Exception {
        if (!(rawSession.getPrincipal() instanceof JwtAuthenticationToken auth) || !hasRole(auth, "ROLE_MERCHANT")) {
            rawSession.close(CloseStatus.POLICY_VIOLATION.withReason("Chỉ tài khoản MERCHANT mới được kết nối"));
            return;
        }
        Long storeId;
        try {
            String bearer = "Bearer " + auth.getToken().getTokenValue();
            storeId = catalogClient.fetchMyStore(bearer).id();
        } catch (Exception ex) {
            rawSession.close(CloseStatus.POLICY_VIOLATION.withReason("Không tìm thấy cửa hàng của tài khoản này"));
            return;
        }

        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(
                rawSession, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES
        );
        rawSession.getAttributes().put(ATTR_STORE_ID, storeId);
        storeSessions.computeIfAbsent(storeId, id -> new CopyOnWriteArraySet<>()).add(safeSession);
        sendJson(safeSession, Map.of("type", "CONNECTED", "storeId", storeId));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        if ("PING".equalsIgnoreCase(message.getPayload())) {
            try {
                session.sendMessage(new TextMessage("PONG"));
            } catch (IOException ex) {
                log.debug("Không gửi được PONG cho session {}: {}", session.getId(), ex.getMessage());
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        removeSession(session);
    }

    @Override
    public void publishOrderCreated(Order order) {
        broadcastToStore(order.getStoreId(), Map.of("type", "ORDER_CREATED", "order", OrderResponse.from(order)));
    }

    @Override
    public void publishOrderUpdated(Order order) {
        broadcastToStore(order.getStoreId(), Map.of("type", "ORDER_UPDATED", "order", OrderResponse.from(order)));
    }

    private void broadcastToStore(Long storeId, Map<String, Object> payload) {
        if (storeId == null) {
            return;
        }
        Set<WebSocketSession> sessions = storeSessions.get(storeId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            log.warn("Không serialize được sự kiện WebSocket cho store {}: {}", storeId, ex.getMessage());
            return;
        }
        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                sessions.remove(session);
                continue;
            }
            try {
                session.sendMessage(new TextMessage(json));
            } catch (Exception ex) {
                log.debug("Lỗi gửi WebSocket cho store {}: {}", storeId, ex.getMessage());
                sessions.remove(session);
            }
        }
    }

    private void sendJson(WebSocketSession session, Map<String, Object> payload) {
        try {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
        } catch (Exception ex) {
            log.debug("Lỗi gửi thông điệp WebSocket khởi tạo: {}", ex.getMessage());
        }
    }

    private void removeSession(WebSocketSession rawSession) {
        Object storeIdObj = rawSession.getAttributes().get(ATTR_STORE_ID);
        if (!(storeIdObj instanceof Long storeId)) {
            return;
        }
        Set<WebSocketSession> sessions = storeSessions.get(storeId);
        if (sessions != null) {
            sessions.removeIf(s -> s.getId().equals(rawSession.getId()));
            if (sessions.isEmpty()) {
                storeSessions.remove(storeId, sessions);
            }
        }
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }
}
