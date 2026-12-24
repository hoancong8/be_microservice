package com.example.userservice.infrastructure.persistence.adapter;

import com.example.userservice.application.port.output.MerchantProfileRepositoryPort;
import com.example.userservice.domain.model.MerchantProfile;
import com.example.userservice.infrastructure.persistence.entity.MerchantProfileJpaEntity;
import com.example.userservice.infrastructure.persistence.repository.SpringDataMerchantProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MerchantProfileRepositoryAdapter implements MerchantProfileRepositoryPort {

    private final SpringDataMerchantProfileRepository springDataRepository;

    @Override
    public Optional<MerchantProfile> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<MerchantProfile> findByKeycloakId(String keycloakId) {
        return springDataRepository.findByKeycloakId(keycloakId).map(this::toDomain);
    }

    @Override
    public List<MerchantProfile> findByApprovalStatus(String approvalStatus) {
        return springDataRepository.findByApprovalStatus(approvalStatus).stream().map(this::toDomain).toList();
    }

    @Override
    public MerchantProfile save(MerchantProfile domain) {
        MerchantProfileJpaEntity entity = new MerchantProfileJpaEntity();
        entity.setId(domain.getId());
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setTaxCode(domain.getTaxCode());
        entity.setBankName(domain.getBankName());
        entity.setBankAccountNumber(domain.getBankAccountNumber());
        entity.setBankAccountHolder(domain.getBankAccountHolder());
        entity.setApprovalStatus(domain.getApprovalStatus());
        entity.setCreatedAt(domain.getCreatedAt());
        return toDomain(springDataRepository.save(entity));
    }

    private MerchantProfile toDomain(MerchantProfileJpaEntity entity) {
        return new MerchantProfile(
                entity.getId(),
                entity.getKeycloakId(),
                entity.getTaxCode(),
                entity.getBankName(),
                entity.getBankAccountNumber(),
                entity.getBankAccountHolder(),
                entity.getApprovalStatus(),
                entity.getCreatedAt()
        );
    }
}
