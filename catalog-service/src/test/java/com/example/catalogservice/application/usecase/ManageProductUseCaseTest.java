package com.example.catalogservice.application.usecase;

import com.example.catalogservice.application.port.output.CategoryRepositoryPort;
import com.example.catalogservice.application.port.output.ProductRepositoryPort;
import com.example.catalogservice.application.port.output.StoreRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.catalogservice.domain.model.Product;
import com.example.catalogservice.domain.model.Store;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManageProductUseCaseTest {

    @Mock
    private StoreRepositoryPort storeRepository;
    @Mock
    private CategoryRepositoryPort categoryRepository;
    @Mock
    private ProductRepositoryPort productRepository;

    @InjectMocks
    private ManageProductUseCase manageProductUseCase;

    @Test
    void update_rejectsDifferentMerchantWithForbidden() {
        Product product = new Product(10L, 1L, "Shop A", 1L, "Electronics",
                "Laptop", "Desc", new BigDecimal("1500.00"), 5, null, true, 0L);
        Store ownerStore = new Store(1L, "merchant-a", "Shop A", null, "123 Le Loi", null, null, "ACTIVE");

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(storeRepository.findById(1L)).thenReturn(Optional.of(ownerStore));

        DomainException ex = assertThrows(DomainException.class,
                () -> manageProductUseCase.update("merchant-b", 10L, 1L,
                        "Laptop", "Desc", new BigDecimal("1500.00"), 5, null, true));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateStatus_togglesActiveForOwner() {
        Product product = new Product(10L, 1L, "Shop A", 1L, "Electronics",
                "Laptop", "Desc", new BigDecimal("1500.00"), 5, null, true, 0L);
        Store ownerStore = new Store(1L, "merchant-a", "Shop A", null, "123 Le Loi", null, null, "ACTIVE");

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(storeRepository.findById(1L)).thenReturn(Optional.of(ownerStore));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = manageProductUseCase.updateStatus("merchant-a", 10L, false);

        assertEquals(false, updated.getIsActive());
        verify(productRepository).save(product);
    }
}
