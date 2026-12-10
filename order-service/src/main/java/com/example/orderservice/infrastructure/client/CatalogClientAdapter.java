package com.example.orderservice.infrastructure.client;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class CatalogClientAdapter implements CatalogClientPort {

    private final RestClient catalogClient;

    public CatalogClientAdapter(@Value("${services.catalog.url}") String catalogServiceUrl) {
        this.catalogClient = RestClient.builder().baseUrl(catalogServiceUrl).build();
    }

    @Override
    public ProductInfo fetchProduct(Long productId) {
        try {
            ProductInfo product = catalogClient.get()
                    .uri("/api/catalog/products/{id}", productId)
                    .retrieve()
                    .body(ProductInfo.class);
            if (product == null) {
                throw new DomainException(DomainErrorType.BAD_REQUEST, "Không tìm thấy sản phẩm: " + productId);
            }
            return product;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Sản phẩm không tồn tại: " + productId);
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới catalog-service");
        }
    }
}
