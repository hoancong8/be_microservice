package com.example.orderservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Voucher {

    private static final Set<String> ALLOWED_DISCOUNT_TYPES = Set.of("FIXED", "PERCENT");
    private static final Set<String> ALLOWED_DISTRIBUTION_TYPES = Set.of("CLAIMABLE", "CHECKOUT_VISIBLE", "AUTO_GRANT");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private Long id;
    private String code;
    private String title;
    private String voucherGroup;
    private String distributionType;
    private String issuerType;
    private Long storeId;
    private String createdByKeycloakId;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minOrderAmount;
    private Integer maxUsage;
    private Integer usedCount;
    private Integer reservedCount;
    private Integer maxClaims;
    private Integer claimedCount;
    private Integer usageLimitPerUser;
    private Instant startAt;
    private Instant endAt;
    private boolean active;
    private List<Long> productIds;
    private Long version;
    private Instant createdAt;

    public static Voucher createForShop(Long storeId, String creatorKeycloakId,
                                        String code, String title, String distributionType,
                                        String discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                                        BigDecimal minOrderAmount, Integer maxUsage, Integer usageLimitPerUser,
                                        Instant startAt, Instant endAt, List<Long> productIds) {
        String normalizedCode = normalizeCode(code);
        String normalizedDiscountType = normalizeDiscountType(discountType);
        String normalizedDistribution = normalizeDistributionType(distributionType);
        BigDecimal normalizedMinOrder = minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO;
        int normalizedLimitPerUser = usageLimitPerUser != null ? usageLimitPerUser : 1;
        List<Long> safeProductIds = sanitizeProductIds(productIds);

        validateRules(normalizedDiscountType, discountValue, maxDiscountAmount,
                normalizedMinOrder, maxUsage, normalizedLimitPerUser, startAt, endAt, 0);

        return new Voucher(
                null, normalizedCode, title.trim(), "SHOP", normalizedDistribution,
                "SHOP", storeId, creatorKeycloakId, normalizedDiscountType, discountValue,
                maxDiscountAmount, normalizedMinOrder, maxUsage, 0, 0,
                maxUsage, 0, normalizedLimitPerUser,
                startAt, endAt, true, safeProductIds, null, null
        );
    }

    public void updateForShop(Long merchantStoreId, String title, String distributionType,
                              String discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                              BigDecimal minOrderAmount, Integer maxUsage, Integer usageLimitPerUser,
                              Instant startAt, Instant endAt, List<Long> productIds) {
        ensureOwnedByStore(merchantStoreId);
        String normalizedDiscountType = normalizeDiscountType(discountType);
        String normalizedDistribution = normalizeDistributionType(distributionType);
        BigDecimal normalizedMinOrder = minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO;
        int normalizedLimitPerUser = usageLimitPerUser != null ? usageLimitPerUser : 1;
        int committed = safeInt(usedCount) + safeInt(reservedCount);

        validateRules(normalizedDiscountType, discountValue, maxDiscountAmount,
                normalizedMinOrder, maxUsage, normalizedLimitPerUser, startAt, endAt, committed);

        this.title = title.trim();
        this.distributionType = normalizedDistribution;
        this.discountType = normalizedDiscountType;
        this.discountValue = discountValue;
        this.maxDiscountAmount = maxDiscountAmount;
        this.minOrderAmount = normalizedMinOrder;
        this.maxUsage = maxUsage;
        this.maxClaims = maxUsage;
        this.usageLimitPerUser = normalizedLimitPerUser;
        this.startAt = startAt;
        this.endAt = endAt;
        this.productIds = sanitizeProductIds(productIds);
    }

    public void endNow(Long merchantStoreId) {
        ensureOwnedByStore(merchantStoreId);
        this.active = false;
        this.endAt = Instant.now();
    }

    public void updateActive(Long merchantStoreId, boolean active) {
        ensureOwnedByStore(merchantStoreId);
        this.active = active;
    }

    public void ensureOwnedByStore(Long merchantStoreId) {
        if (!"SHOP".equals(this.issuerType) || this.storeId == null || !this.storeId.equals(merchantStoreId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền thao tác voucher của shop khác");
        }
    }

    public String resolveDisplayStatus(Instant now) {
        if (!this.active || (this.endAt != null && !now.isBefore(this.endAt))) {
            return "ENDED";
        }
        if (this.startAt != null && now.isBefore(this.startAt)) {
            return "UPCOMING";
        }
        return "ONGOING";
    }

    public int getRemainingUsage() {
        return Math.max(0, safeInt(maxUsage) - safeInt(usedCount) - safeInt(reservedCount));
    }

    public String getScopeType() {
        return (productIds == null || productIds.isEmpty()) ? "ALL_SHOP" : "PRODUCT";
    }

    public BigDecimal calculateDiscountForOrder(BigDecimal subtotal, Long orderStoreId,
                                                Map<Long, BigDecimal> itemSubtotalsByProductId,
                                                long userCurrentUsageCount, Instant now) {
        if (!this.active) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá hiện đang tạm ngưng");
        }
        if (this.startAt != null && now.isBefore(this.startAt)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá chưa đến thời gian áp dụng");
        }
        if (this.endAt != null && now.isAfter(this.endAt)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá đã hết hạn");
        }
        if (getRemainingUsage() <= 0) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mã giảm giá đã hết lượt sử dụng");
        }
        if (userCurrentUsageCount >= safeInt(this.usageLimitPerUser)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Bạn đã dùng hết lượt cho mã giảm giá này");
        }
        if ("SHOP".equals(this.issuerType) && (this.storeId == null || !this.storeId.equals(orderStoreId))) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá không áp dụng cho cửa hàng này");
        }

        BigDecimal eligibleAmount = subtotal;
        if (this.productIds != null && !this.productIds.isEmpty()) {
            eligibleAmount = itemSubtotalsByProductId.entrySet().stream()
                    .filter(e -> this.productIds.contains(e.getKey()))
                    .map(Map.Entry::getValue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (eligibleAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá không áp dụng cho sản phẩm nào trong đơn hàng");
            }
        }
        if (this.minOrderAmount != null && eligibleAmount.compareTo(this.minOrderAmount) < 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã giảm giá");
        }

        BigDecimal discount;
        if ("PERCENT".equals(this.discountType)) {
            discount = eligibleAmount.multiply(this.discountValue)
                    .divide(HUNDRED, 2, RoundingMode.DOWN);
            if (this.maxDiscountAmount != null && this.maxDiscountAmount.compareTo(BigDecimal.ZERO) > 0
                    && discount.compareTo(this.maxDiscountAmount) > 0) {
                discount = this.maxDiscountAmount;
            }
        } else {
            discount = this.discountValue;
        }
        return discount.compareTo(eligibleAmount) > 0 ? eligibleAmount : discount;
    }

    private static void validateRules(String discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                                      BigDecimal minOrderAmount, Integer maxUsage, Integer usageLimitPerUser,
                                      Instant startAt, Instant endAt, int committedUsage) {
        if (discountValue == null || discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mức giảm phải lớn hơn 0");
        }
        if ("PERCENT".equals(discountType) && discountValue.compareTo(HUNDRED) > 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mức giảm theo % không được vượt quá 100");
        }
        if (maxDiscountAmount != null && maxDiscountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mức giảm tối đa không hợp lệ");
        }
        if (minOrderAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Đơn tối thiểu không được âm");
        }
        if (maxUsage == null || maxUsage <= 0 || maxUsage < committedUsage) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Tổng lượt sử dụng tối đa không hợp lệ");
        }
        if (usageLimitPerUser == null || usageLimitPerUser <= 0 || usageLimitPerUser > maxUsage) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Lượt dùng/người mua không hợp lệ");
        }
        if (startAt == null || endAt == null || !endAt.isAfter(startAt)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Thời gian kết thúc phải sau thời gian bắt đầu");
        }
    }

    private static String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá không được để trống");
        }
        String trimmed = code.trim().toUpperCase();
        if (!trimmed.matches("[A-Z0-9_-]{3,32}")) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Mã giảm giá chỉ gồm 3-32 ký tự chữ, số, '-' hoặc '_'");
        }
        return trimmed;
    }

    private static String normalizeDiscountType(String discountType) {
        String normalized = discountType == null ? "" : discountType.trim().toUpperCase();
        if (!ALLOWED_DISCOUNT_TYPES.contains(normalized)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Loại giảm giá chỉ chấp nhận FIXED hoặc PERCENT");
        }
        return normalized;
    }

    private static String normalizeDistributionType(String distributionType) {
        if (distributionType == null || distributionType.isBlank()) {
            return "CLAIMABLE";
        }
        String normalized = distributionType.trim().toUpperCase();
        if (!ALLOWED_DISTRIBUTION_TYPES.contains(normalized)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Chế độ hiển thị chỉ chấp nhận CLAIMABLE, CHECKOUT_VISIBLE hoặc AUTO_GRANT");
        }
        return normalized;
    }

    private static List<Long> sanitizeProductIds(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Collections.emptyList();
        }
        return productIds.stream().filter(id -> id != null && id > 0).distinct().toList();
    }

    private static int safeInt(Integer value) {
        return value != null ? value : 0;
    }
}
