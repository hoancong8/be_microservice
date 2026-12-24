package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.MerchantProfileRepositoryPort;
import com.example.userservice.domain.model.MerchantProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManageMerchantApplicationUseCaseTest {

    @Mock
    private MerchantProfileRepositoryPort repository;
    @Mock
    private KeycloakAuthPort keycloakAuth;

    @InjectMocks
    private ManageMerchantApplicationUseCase useCase;

    @Test
    void approve_updatesStatusAndAssignsMerchantRoleInKeycloak() {
        MerchantProfile pending = new MerchantProfile(
                1L, "kc-user-1", "0123456789", "VCB", "999999", "NGUYEN VAN A", "PENDING", Instant.now()
        );
        when(repository.findById(1L)).thenReturn(Optional.of(pending));
        when(repository.save(any(MerchantProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        MerchantProfile approved = useCase.approve(1L);

        assertEquals("APPROVED", approved.getApprovalStatus());
        verify(keycloakAuth).assignRealmRole("kc-user-1", "MERCHANT");
        verify(repository).save(pending);
    }
}
