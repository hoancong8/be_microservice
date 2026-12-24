package com.example.deliveryservice.infrastructure.client;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.deliveryservice.application.port.output.CatalogClientPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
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
}
