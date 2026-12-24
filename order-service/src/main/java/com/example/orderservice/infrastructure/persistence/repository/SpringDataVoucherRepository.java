package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.VoucherJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SpringDataVoucherRepository extends JpaRepository<VoucherJpaEntity, Long> {

    Optional<VoucherJpaEntity> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<VoucherJpaEntity> findByStoreIdOrderByCreatedAtDesc(Long storeId);

    @Query("""
            SELECT v FROM VoucherJpaEntity v
            WHERE v.isActive = true
              AND v.distributionType IN ('CLAIMABLE', 'CHECKOUT_VISIBLE')
              AND v.endAt > :now
              AND (:storeId IS NULL OR v.storeId = :storeId)
            ORDER BY v.createdAt DESC
            """)
    List<VoucherJpaEntity> findPublicActive(@Param("storeId") Long storeId, @Param("now") Instant now);

    @Modifying
    @Query("""
            UPDATE VoucherJpaEntity v
            SET v.reservedCount = v.reservedCount + 1
            WHERE v.id = :id
              AND v.isActive = true
              AND (v.usedCount + v.reservedCount) < v.maxUsage
            """)
    int tryReserveUsage(@Param("id") Long id);

    @Modifying
    @Query("""
            UPDATE VoucherJpaEntity v
            SET v.reservedCount = CASE WHEN v.reservedCount > 0 THEN v.reservedCount - 1 ELSE 0 END
            WHERE v.id = :id
            """)
    void releaseReservedUsage(@Param("id") Long id);

    @Modifying
    @Query("""
            UPDATE VoucherJpaEntity v
            SET v.claimedCount = v.claimedCount + 1
            WHERE v.id = :id
              AND v.isActive = true
              AND (v.maxClaims IS NULL OR v.claimedCount < v.maxClaims)
            """)
    int tryClaim(@Param("id") Long id);
}
