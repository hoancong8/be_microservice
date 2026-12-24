package com.example.orderservice.infrastructure.persistence.adapter;

import com.example.orderservice.application.port.output.VoucherRepositoryPort;
import com.example.orderservice.domain.model.UserVoucher;
import com.example.orderservice.domain.model.Voucher;
import com.example.orderservice.infrastructure.persistence.entity.*;
import com.example.orderservice.infrastructure.persistence.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class VoucherRepositoryAdapter implements VoucherRepositoryPort {

    private static final String CONDITION_PRODUCT_ID = "PRODUCT_ID";

    private final SpringDataVoucherRepository voucherRepository;
    private final SpringDataVoucherConditionRepository conditionRepository;
    private final SpringDataUserVoucherRepository userVoucherRepository;
    private final SpringDataVoucherUsageRepository usageRepository;
    private final SpringDataOrderVoucherRepository orderVoucherRepository;
    private final SpringDataOrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Voucher> findById(Long id) {
        return voucherRepository.findById(id).map(entity -> toDomain(entity, loadProductIds(entity.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Voucher> findByCode(String code) {
        return voucherRepository.findByCodeIgnoreCase(code)
                .map(entity -> toDomain(entity, loadProductIds(entity.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return voucherRepository.existsByCodeIgnoreCase(code);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voucher> findByStoreId(Long storeId) {
        return toDomainList(voucherRepository.findByStoreIdOrderByCreatedAtDesc(storeId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voucher> findPublicActive(Long storeId, Instant now) {
        return toDomainList(voucherRepository.findPublicActive(storeId, now));
    }

    @Override
    @Transactional
    public Voucher save(Voucher domain) {
        VoucherJpaEntity entity = domain.getId() != null
                ? voucherRepository.findById(domain.getId()).orElseGet(VoucherJpaEntity::new)
                : new VoucherJpaEntity();

        entity.setCode(domain.getCode());
        entity.setTitle(domain.getTitle());
        entity.setVoucherGroup(domain.getVoucherGroup());
        entity.setDistributionType(domain.getDistributionType());
        entity.setIssuerType(domain.getIssuerType());
        entity.setStoreId(domain.getStoreId());
        entity.setCreatedByKeycloakId(domain.getCreatedByKeycloakId());
        entity.setDiscountType(domain.getDiscountType());
        entity.setDiscountValue(domain.getDiscountValue());
        entity.setMaxDiscountAmount(domain.getMaxDiscountAmount());
        entity.setMinOrderAmount(domain.getMinOrderAmount());
        entity.setMaxUsage(domain.getMaxUsage());
        entity.setUsedCount(domain.getUsedCount() != null ? domain.getUsedCount() : 0);
        entity.setReservedCount(domain.getReservedCount() != null ? domain.getReservedCount() : 0);
        entity.setMaxClaims(domain.getMaxClaims());
        entity.setClaimedCount(domain.getClaimedCount() != null ? domain.getClaimedCount() : 0);
        entity.setUsageLimitPerUser(domain.getUsageLimitPerUser());
        entity.setStartAt(domain.getStartAt());
        entity.setEndAt(domain.getEndAt());
        entity.setActive(domain.isActive());

        VoucherJpaEntity saved = voucherRepository.saveAndFlush(entity);

        conditionRepository.deleteByVoucherIdAndConditionType(saved.getId(), CONDITION_PRODUCT_ID);
        List<Long> productIds = domain.getProductIds() != null ? domain.getProductIds() : Collections.emptyList();
        if (!productIds.isEmpty()) {
            VoucherConditionJpaEntity condition = new VoucherConditionJpaEntity();
            condition.setVoucher(saved);
            condition.setConditionType(CONDITION_PRODUCT_ID);
            condition.setOperator("IN");
            condition.setConditionValue(productIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            conditionRepository.save(condition);
        }
        return toDomain(saved, productIds);
    }

    @Override
    @Transactional
    public boolean tryReserveUsage(Long voucherId) {
        return voucherRepository.tryReserveUsage(voucherId) > 0;
    }

    @Override
    @Transactional
    public boolean tryClaim(Long voucherId) {
        return voucherRepository.tryClaim(voucherId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public long countUserUsages(Long voucherId, String userKeycloakId) {
        return usageRepository.countByVoucherIdAndUserKeycloakIdAndStatusIn(
                voucherId, userKeycloakId, List.of("RESERVED", "CONFIRMED")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserVoucher> findUserVoucher(Long voucherId, String userKeycloakId) {
        return userVoucherRepository.findByVoucherIdAndUserKeycloakId(voucherId, userKeycloakId)
                .map(entity -> toUserVoucherDomain(entity, loadProductIds(entity.getVoucher().getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserVoucher> findUserVouchers(String userKeycloakId) {
        List<UserVoucherJpaEntity> entities = userVoucherRepository.findByUserKeycloakIdOrderBySavedAtDesc(userKeycloakId);
        if (entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> voucherIds = entities.stream().map(e -> e.getVoucher().getId()).distinct().toList();
        Map<Long, List<Long>> productMap = loadProductIdsMap(voucherIds);
        return entities.stream()
                .map(entity -> toUserVoucherDomain(
                        entity,
                        productMap.getOrDefault(entity.getVoucher().getId(), Collections.emptyList())
                ))
                .toList();
    }

    @Override
    @Transactional
    public UserVoucher saveUserVoucher(Voucher voucher, String userKeycloakId, String source) {
        VoucherJpaEntity voucherRef = voucherRepository.getReferenceById(voucher.getId());
        UserVoucherJpaEntity entity = new UserVoucherJpaEntity();
        entity.setVoucher(voucherRef);
        entity.setUserKeycloakId(userKeycloakId);
        entity.setSource(source);
        entity.setStatus("AVAILABLE");
        entity.setSavedAt(Instant.now());
        entity.setUserStartAt(voucher.getStartAt());
        entity.setUserEndAt(voucher.getEndAt());
        entity.setUsedCount(0);
        try {
            UserVoucherJpaEntity saved = userVoucherRepository.save(entity);
            List<Long> productIds = voucher.getProductIds() != null ? voucher.getProductIds() : Collections.emptyList();
            return toUserVoucherDomain(saved, productIds);
        } catch (DataIntegrityViolationException ex) {
            throw new com.example.common.exception.DomainException(
                    com.example.common.exception.DomainErrorType.CONFLICT, "Bạn đã lưu mã giảm giá này rồi");
        }
    }

    @Override
    @Transactional
    public void recordOrderVoucherUsage(Voucher voucher, Long userVoucherId, String userKeycloakId,
                                        Long orderId, BigDecimal discountAmount) {
        VoucherJpaEntity voucherRef = voucherRepository.getReferenceById(voucher.getId());
        OrderJpaEntity orderRef = orderRepository.getReferenceById(orderId);

        VoucherUsageJpaEntity usage = new VoucherUsageJpaEntity();
        usage.setVoucher(voucherRef);
        usage.setUserVoucherId(userVoucherId);
        usage.setUserKeycloakId(userKeycloakId);
        usage.setOrderId(orderId);
        usage.setDiscountAmount(discountAmount);
        usage.setStatus("RESERVED");
        usage.setReservedAt(Instant.now());
        usageRepository.save(usage);

        OrderVoucherJpaEntity snapshot = new OrderVoucherJpaEntity();
        snapshot.setOrder(orderRef);
        snapshot.setVoucherId(voucher.getId());
        snapshot.setVoucherCodeSnapshot(voucher.getCode());
        snapshot.setVoucherGroup(voucher.getVoucherGroup());
        snapshot.setStoreId(voucher.getStoreId());
        snapshot.setDiscountAmount(discountAmount);
        orderVoucherRepository.save(snapshot);

        if (userVoucherId != null) {
            userVoucherRepository.findById(userVoucherId).ifPresent(uv -> {
                uv.setUsedCount(uv.getUsedCount() + 1);
                uv.setLastUsedAt(Instant.now());
                if (uv.getUsedCount() >= voucher.getUsageLimitPerUser()) {
                    uv.setStatus("USED");
                }
                userVoucherRepository.save(uv);
            });
        }
    }

    @Override
    @Transactional
    public void releaseOrderVoucherUsage(Long orderId) {
        List<VoucherUsageJpaEntity> reservedUsages = usageRepository.findByOrderIdAndStatus(orderId, "RESERVED");
        for (VoucherUsageJpaEntity usage : reservedUsages) {
            usage.setStatus("RELEASED");
            usage.setReleasedAt(Instant.now());
            usageRepository.save(usage);
            voucherRepository.releaseReservedUsage(usage.getVoucher().getId());

            if (usage.getUserVoucherId() != null) {
                userVoucherRepository.findById(usage.getUserVoucherId()).ifPresent(uv -> {
                    uv.setUsedCount(Math.max(0, uv.getUsedCount() - 1));
                    uv.setStatus("AVAILABLE");
                    userVoucherRepository.save(uv);
                });
            }
        }
    }

    private List<Voucher> toDomainList(List<VoucherJpaEntity> entities) {
        if (entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = entities.stream().map(VoucherJpaEntity::getId).toList();
        Map<Long, List<Long>> productMap = loadProductIdsMap(ids);
        return entities.stream()
                .map(entity -> toDomain(entity, productMap.getOrDefault(entity.getId(), Collections.emptyList())))
                .toList();
    }

    private Map<Long, List<Long>> loadProductIdsMap(List<Long> voucherIds) {
        Map<Long, List<Long>> productMap = new HashMap<>();
        for (VoucherConditionJpaEntity condition : conditionRepository.findByVoucherIdIn(voucherIds)) {
            if (CONDITION_PRODUCT_ID.equals(condition.getConditionType())) {
                productMap.put(condition.getVoucher().getId(), parseIds(condition.getConditionValue()));
            }
        }
        return productMap;
    }

    private List<Long> loadProductIds(Long voucherId) {
        return conditionRepository.findByVoucherId(voucherId).stream()
                .filter(c -> CONDITION_PRODUCT_ID.equals(c.getConditionType()))
                .findFirst()
                .map(c -> parseIds(c.getConditionValue()))
                .orElse(Collections.emptyList());
    }

    private List<Long> parseIds(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .toList();
    }

    private Voucher toDomain(VoucherJpaEntity entity, List<Long> productIds) {
        return new Voucher(
                entity.getId(),
                entity.getCode(),
                entity.getTitle(),
                entity.getVoucherGroup(),
                entity.getDistributionType(),
                entity.getIssuerType(),
                entity.getStoreId(),
                entity.getCreatedByKeycloakId(),
                entity.getDiscountType(),
                entity.getDiscountValue(),
                entity.getMaxDiscountAmount(),
                entity.getMinOrderAmount(),
                entity.getMaxUsage(),
                entity.getUsedCount(),
                entity.getReservedCount(),
                entity.getMaxClaims(),
                entity.getClaimedCount(),
                entity.getUsageLimitPerUser(),
                entity.getStartAt(),
                entity.getEndAt(),
                entity.isActive(),
                productIds,
                entity.getVersion(),
                entity.getCreatedAt()
        );
    }

    private UserVoucher toUserVoucherDomain(UserVoucherJpaEntity entity, List<Long> productIds) {
        VoucherJpaEntity v = entity.getVoucher();
        List<Long> safeProductIds = productIds != null ? productIds : Collections.emptyList();
        String scopeType = safeProductIds.isEmpty() ? "ALL_SHOP" : "PRODUCT";
        return new UserVoucher(
                entity.getId(),
                v.getId(),
                v.getCode(),
                v.getTitle(),
                v.getStoreId(),
                scopeType,
                safeProductIds,
                v.getDiscountType(),
                v.getDiscountValue(),
                v.getMaxDiscountAmount(),
                v.getMinOrderAmount(),
                entity.getUserKeycloakId(),
                entity.getSource(),
                entity.getStatus(),
                entity.getSavedAt(),
                entity.getUserStartAt(),
                entity.getUserEndAt(),
                entity.getUsedCount()
        );
    }
}
