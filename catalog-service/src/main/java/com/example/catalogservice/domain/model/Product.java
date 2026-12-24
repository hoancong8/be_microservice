package com.example.catalogservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Long id;
    private Long storeId;
    private String storeName;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String imageUrl;
    private Boolean isActive;
    private Long version;

    /** Đảm bảo chỉ chủ sở hữu cửa hàng mới được phép chỉnh sửa sản phẩm. */
    public void ensureOwnedBy(String requesterKeycloakId, String storeOwnerKeycloakId) {
        if (!storeOwnerKeycloakId.equals(requesterKeycloakId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền sửa sản phẩm của shop khác");
        }
    }
}
