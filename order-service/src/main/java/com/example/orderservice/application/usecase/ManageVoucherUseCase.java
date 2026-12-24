package com.example.orderservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.VoucherRepositoryPort;
import com.example.orderservice.domain.model.UserVoucher;
import com.example.orderservice.domain.model.Voucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ManageVoucherUseCase {

    private final VoucherRepositoryPort voucherRepository;
    private final CatalogClientPort catalogClient;

    public ManageVoucherUseCase(VoucherRepositoryPort voucherRepository, CatalogClientPort catalogClient) {
        this.voucherRepository = voucherRepository;
        this.catalogClient = catalogClient;
    }

    public Voucher createForShop(String authorizationHeader, String requesterKeycloakId,
                                 String code, String title, String distributionType,
                                 String discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                                 BigDecimal minOrderAmount, Integer maxUsage, Integer usageLimitPerUser,
                                 Instant startAt, Instant endAt, List<Long> productIds) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        validateOwnedProducts(authorizationHeader, productIds);
        Voucher voucher = Voucher.createForShop(
                myStore.id(), requesterKeycloakId, code, title, distributionType,
                discountType, discountValue, maxDiscountAmount, minOrderAmount,
                maxUsage, usageLimitPerUser, startAt, endAt, productIds
        );
        if (voucherRepository.existsByCode(voucher.getCode())) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mã giảm giá '" + voucher.getCode() + "' đã tồn tại");
        }
        return voucherRepository.save(voucher);
    }

    public List<Voucher> getMyStoreVouchers(String authorizationHeader, String tab) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        List<Voucher> all = voucherRepository.findByStoreId(myStore.id());
        if (tab == null || tab.isBlank()) {
            return all;
        }
        String normalizedTab = tab.trim().toUpperCase();
        Instant now = Instant.now();
        if ("ACTIVE".equals(normalizedTab)) {
            return all.stream().filter(v -> !"ENDED".equals(v.resolveDisplayStatus(now))).toList();
        }
        if ("ENDED".equals(normalizedTab)) {
            return all.stream().filter(v -> "ENDED".equals(v.resolveDisplayStatus(now))).toList();
        }
        return all;
    }

    public Voucher getMyStoreVoucher(Long voucherId, String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        Voucher voucher = findVoucher(voucherId);
        voucher.ensureOwnedByStore(myStore.id());
        return voucher;
    }

    public Voucher updateForShop(Long voucherId, String authorizationHeader,
                                 String title, String distributionType,
                                 String discountType, BigDecimal discountValue, BigDecimal maxDiscountAmount,
                                 BigDecimal minOrderAmount, Integer maxUsage, Integer usageLimitPerUser,
                                 Instant startAt, Instant endAt, List<Long> productIds) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        Voucher voucher = findVoucher(voucherId);
        validateOwnedProducts(authorizationHeader, productIds);
        voucher.updateForShop(
                myStore.id(), title, distributionType, discountType, discountValue,
                maxDiscountAmount, minOrderAmount, maxUsage, usageLimitPerUser,
                startAt, endAt, productIds
        );
        return voucherRepository.save(voucher);
    }

    public Voucher endForShop(Long voucherId, String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        Voucher voucher = findVoucher(voucherId);
        voucher.endNow(myStore.id());
        return voucherRepository.save(voucher);
    }

    public Voucher updateStatusForShop(Long voucherId, String authorizationHeader, boolean active) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        Voucher voucher = findVoucher(voucherId);
        voucher.updateActive(myStore.id(), active);
        return voucherRepository.save(voucher);
    }

    public List<Voucher> getPublicVouchers(Long storeId, Long productId) {
        return voucherRepository.findPublicActive(storeId, Instant.now()).stream()
                .filter(v -> v.getRemainingUsage() > 0)
                .filter(v -> productId == null
                        || v.getProductIds() == null
                        || v.getProductIds().isEmpty()
                        || v.getProductIds().contains(productId))
                .toList();
    }

    public UserVoucher claimVoucher(Long voucherId, String userKeycloakId) {
        Voucher voucher = findVoucher(voucherId);
        if ("SHOP".equals(voucher.getIssuerType()) && voucher.getStoreId() != null) {
            CatalogClientPort.StoreInfo store = catalogClient.fetchStoreById(voucher.getStoreId());
            if (userKeycloakId.equals(store.ownerKeycloakId())) {
                throw new DomainException(DomainErrorType.FORBIDDEN,
                        "Chủ cửa hàng không thể lưu mã giảm giá của chính shop mình");
            }
        }
        Instant now = Instant.now();
        if (!voucher.isActive() || (voucher.getEndAt() != null && !now.isBefore(voucher.getEndAt()))) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã giảm giá đã hết hạn hoặc tạm ngưng");
        }
        if (voucher.getRemainingUsage() <= 0) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mã giảm giá đã hết lượt sử dụng");
        }
        if (voucherRepository.findUserVoucher(voucherId, userKeycloakId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Bạn đã lưu mã giảm giá này rồi");
        }
        if (!voucherRepository.tryClaim(voucherId)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mã giảm giá đã hết lượt lưu");
        }
        return voucherRepository.saveUserVoucher(voucher, userKeycloakId, "CLAIMED");
    }

    public List<UserVoucher> getMyWallet(String userKeycloakId) {
        return voucherRepository.findUserVouchers(userKeycloakId);
    }

    private Voucher findVoucher(Long voucherId) {
        return voucherRepository.findById(voucherId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy mã giảm giá: " + voucherId));
    }

    private void validateOwnedProducts(String authorizationHeader, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }
        Set<Long> ownedIds = catalogClient.fetchMyProducts(authorizationHeader).stream()
                .map(CatalogClientPort.ProductInfo::id)
                .collect(Collectors.toSet());
        for (Long pid : productIds) {
            if (pid != null && !ownedIds.contains(pid)) {
                throw new DomainException(DomainErrorType.FORBIDDEN,
                        "Sản phẩm #" + pid + " không thuộc cửa hàng của bạn");
            }
        }
    }
}
