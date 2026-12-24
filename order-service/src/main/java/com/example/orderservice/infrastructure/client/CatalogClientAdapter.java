package com.example.orderservice.infrastructure.client;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CatalogClientPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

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

    @Override
    public StoreInfo fetchStoreById(Long storeId) {
        try {
            StoreInfo store = catalogClient.get()
                    .uri("/api/catalog/stores/{id}", storeId)
                    .retrieve()
                    .body(StoreInfo.class);
            if (store == null) {
                throw new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy cửa hàng: " + storeId);
            }
            return store;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy cửa hàng: " + storeId);
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới catalog-service");
        }
    }

    @Override
    public StoreInfo fetchMyStore(String authorizationHeader) {
        try {
            StoreInfo store = catalogClient.get()
                    .uri("/api/catalog/stores/me")
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(StoreInfo.class);
            if (store == null) {
                throw new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa tạo cửa hàng");
            }
            return store;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa tạo cửa hàng");
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized ex) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền truy cập thông tin cửa hàng");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới catalog-service");
        }
    }

    @Override
    public List<ProductInfo> fetchMyProducts(String authorizationHeader) {
        try {
            List<ProductInfo> products = catalogClient.get()
                    .uri("/api/catalog/products/me")
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return products != null ? products : Collections.emptyList();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa tạo cửa hàng");
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized ex) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền truy cập sản phẩm của cửa hàng");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới catalog-service");
        }
    }
}
