package com.example.deliveryservice.infrastructure.persistence.adapter;

import com.example.deliveryservice.application.port.output.DeliveryRepositoryPort;
import com.example.deliveryservice.domain.model.Delivery;
import com.example.deliveryservice.infrastructure.persistence.entity.DeliveryJpaEntity;
import com.example.deliveryservice.infrastructure.persistence.repository.SpringDataDeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DeliveryRepositoryAdapter implements DeliveryRepositoryPort {

    private final SpringDataDeliveryRepository springDataRepository;

    @Override
    public Optional<Delivery> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Delivery> findByOrderId(Long orderId) {
        return springDataRepository.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public List<Delivery> findByStatus(String status) {
        return springDataRepository.findByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Delivery> findByStoreId(Long storeId) {
        return springDataRepository.findByStoreIdOrderByIdDesc(storeId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Delivery> findByUserOrShipper(String keycloakId) {
        return springDataRepository.findByCustomerKeycloakIdOrShipperKeycloakId(keycloakId, keycloakId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Delivery save(Delivery domain) {
        DeliveryJpaEntity entity = domain.getId() != null
                ? springDataRepository.findById(domain.getId()).orElseGet(DeliveryJpaEntity::new)
                : new DeliveryJpaEntity();
        entity.setTrackingCode(domain.getTrackingCode());
        entity.setOrderId(domain.getOrderId());
        entity.setStoreId(domain.getStoreId());
        entity.setCustomerKeycloakId(domain.getCustomerKeycloakId());
        entity.setShipperKeycloakId(domain.getShipperKeycloakId());
        entity.setShippingType(domain.getShippingType());
        entity.setPickupAddress(domain.getPickupAddress());
        entity.setPickupLat(domain.getPickupLat());
        entity.setPickupLng(domain.getPickupLng());
        entity.setDropoffAddress(domain.getDropoffAddress());
        entity.setDropoffLat(domain.getDropoffLat());
        entity.setDropoffLng(domain.getDropoffLng());
        entity.setOtpCode(domain.getOtpCode());
        entity.setPackingProofUrl(domain.getPackingProofUrl());
        entity.setStatus(domain.getStatus());
        entity.setAssignedAt(domain.getAssignedAt());
        entity.setDeliveredAt(domain.getDeliveredAt());
        return toDomain(springDataRepository.save(entity));
    }

    private Delivery toDomain(DeliveryJpaEntity entity) {
        return new Delivery(
                entity.getId(),
                entity.getTrackingCode(),
                entity.getOrderId(),
                entity.getStoreId(),
                entity.getCustomerKeycloakId(),
                entity.getShipperKeycloakId(),
                entity.getShippingType() != null ? entity.getShippingType() : "STANDARD",
                entity.getPickupAddress(),
                entity.getPickupLat(),
                entity.getPickupLng(),
                entity.getDropoffAddress(),
                entity.getDropoffLat(),
                entity.getDropoffLng(),
                entity.getOtpCode(),
                entity.getPackingProofUrl(),
                entity.getStatus(),
                entity.getAssignedAt(),
                entity.getDeliveredAt()
        );
    }
}
