package com.example.orderservice.application.usecase;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    @Mock
    private OrderRepositoryPort orderRepository;
    @Mock
    private CatalogClientPort catalogClient;

    @InjectMocks
    private CreateOrderUseCase createOrderUseCase;

    @Test
    void execute_rejectsWhenStockInsufficient() {
        when(catalogClient.fetchProduct(1L))
                .thenReturn(new CatalogClientPort.ProductInfo(1L, "iPhone 16", new BigDecimal("25000000"), 1));

        DomainException ex = assertThrows(DomainException.class,
                () -> createOrderUseCase.execute("customer-1", 1L, 3));

        assertEquals(DomainErrorType.BAD_REQUEST, ex.getErrorType());
        verify(orderRepository, never()).save(any());
    }
}
