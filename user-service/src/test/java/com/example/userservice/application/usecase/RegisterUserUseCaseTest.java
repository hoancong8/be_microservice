package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private KeycloakAuthPort keycloakAuth;
    @Mock
    private UserRepositoryPort userRepository;

    @InjectMocks
    private RegisterUserUseCase registerUserUseCase;

    @Test
    void execute_createsKeycloakUserAndSavesInitialProfile() {
        when(keycloakAuth.register("nam", "nam@example.com", "123456", "Nguyen Van Nam"))
                .thenReturn("kc-uuid-123");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = registerUserUseCase.execute("nam", "nam@example.com", "123456", "Nguyen Van Nam");

        assertEquals("kc-uuid-123", created.getKeycloakId());
        assertEquals("Nguyen Van Nam", created.getFullName());
        assertEquals("STANDARD", created.getTier());
        assertEquals(0, created.getPoints());
        verify(userRepository).save(any(User.class));
    }
}
