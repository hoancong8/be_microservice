package com.example.userservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ApplyMerchantRequest(
        @NotBlank(message = "Mã số thuế / CCCD không được để trống") String taxCode,
        @NotBlank(message = "Tên ngân hàng không được để trống") String bankName,
        @NotBlank(message = "Số tài khoản không được để trống") String bankAccountNumber,
        @NotBlank(message = "Tên chủ tài khoản không được để trống") String bankAccountHolder
) {
}
