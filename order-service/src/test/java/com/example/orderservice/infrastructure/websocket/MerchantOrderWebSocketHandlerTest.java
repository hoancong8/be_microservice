package com.example.orderservice.infrastructure.websocket;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantOrderWebSocketHandlerTest {

    @Mock
    private CatalogClientPort catalogClient;

    @Test
    void publishOrderCreated_pushesJsonOnlyToOwningStore() throws Exception {
        MerchantOrderWebSocketHandler handler = new MerchantOrderWebSocketHandler(catalogClient, new ObjectMapper());

        WebSocketSession store10Session = mockMerchantSession("s1", "merch-10", 10L);
        WebSocketSession store20Session = mockMerchantSession("s2", "merch-20", 20L);

        handler.afterConnectionEstablished(store10Session);
        handler.afterConnectionEstablished(store20Session);

        Order order = Order.createPending("cust-1", 10L,
                List.of(new OrderItem(1L, 5L, "iPhone 16", new BigDecimal("25000000"), 1)),
                BigDecimal.ZERO, null, "Ha Noi", "0900", null, null);
        order.setId(99L);
        order.setOrderCode("ORD-12345678");

        handler.publishOrderCreated(order);

        ArgumentCaptor<TextMessage> captor = ArgumentCaptor.forClass(TextMessage.class);
        verify(store10Session, org.mockito.Mockito.times(2)).sendMessage(captor.capture());
        List<String> payloads = captor.getAllValues().stream().map(TextMessage::getPayload).toList();
        assertTrue(payloads.get(0).contains("\"CONNECTED\""));
        assertTrue(payloads.get(1).contains("\"ORDER_CREATED\""));
        assertTrue(payloads.get(1).contains("\"ORD-12345678\""));

        // Store 20 only receives CONNECTED, never Store 10's order
        verify(store20Session, org.mockito.Mockito.times(1)).sendMessage(any());
    }

    @Test
    void afterConnectionEstablished_closesNonMerchantSession() throws Exception {
        MerchantOrderWebSocketHandler handler = new MerchantOrderWebSocketHandler(catalogClient, new ObjectMapper());
        WebSocketSession customerSession = mock(WebSocketSession.class);
        Jwt jwt = Jwt.withTokenValue("tok-cust")
                .header("alg", "none")
                .subject("cust-1")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
        when(customerSession.getPrincipal()).thenReturn(
                new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));

        handler.afterConnectionEstablished(customerSession);

        verify(customerSession).close(any(CloseStatus.class));
        verify(customerSession, never()).sendMessage(any());
    }

    private WebSocketSession mockMerchantSession(String sessionId, String subject, long storeId) {
        WebSocketSession session = mock(WebSocketSession.class);
        Map<String, Object> attrs = new HashMap<>();
        Jwt jwt = Jwt.withTokenValue("tok-" + storeId)
                .header("alg", "none")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
        org.mockito.Mockito.lenient().when(session.isOpen()).thenReturn(true);
        when(session.getAttributes()).thenReturn(attrs);
        when(session.getPrincipal()).thenReturn(
                new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_MERCHANT"))));
        when(catalogClient.fetchMyStore("Bearer tok-" + storeId))
                .thenReturn(new CatalogClientPort.StoreInfo(storeId, subject, "Shop " + storeId, "HN", null, null));
        return session;
    }
}
