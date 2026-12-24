package com.example.userservice.infrastructure.config;

import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.MerchantProfileRepositoryPort;
import com.example.userservice.application.port.output.ShipperProfileRepositoryPort;
import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.application.usecase.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KeycloakProperties.class)
public class UseCaseConfig {

    @Bean
    public GetOrCreateProfileUseCase getOrCreateProfileUseCase(UserRepositoryPort userRepository) {
        return new GetOrCreateProfileUseCase(userRepository);
    }

    @Bean
    public UpdateProfileUseCase updateProfileUseCase(UserRepositoryPort userRepository,
                                                     GetOrCreateProfileUseCase getOrCreateProfileUseCase) {
        return new UpdateProfileUseCase(userRepository, getOrCreateProfileUseCase);
    }

    @Bean
    public RegisterUserUseCase registerUserUseCase(KeycloakAuthPort keycloakAuth,
                                                   UserRepositoryPort userRepository) {
        return new RegisterUserUseCase(keycloakAuth, userRepository);
    }

    @Bean
    public LoginUseCase loginUseCase(KeycloakAuthPort keycloakAuth) {
        return new LoginUseCase(keycloakAuth);
    }

    @Bean
    public RefreshTokenUseCase refreshTokenUseCase(KeycloakAuthPort keycloakAuth) {
        return new RefreshTokenUseCase(keycloakAuth);
    }

    @Bean
    public LogoutUseCase logoutUseCase(KeycloakAuthPort keycloakAuth) {
        return new LogoutUseCase(keycloakAuth);
    }

    @Bean
    public ForgotPasswordUseCase forgotPasswordUseCase(KeycloakAuthPort keycloakAuth) {
        return new ForgotPasswordUseCase(keycloakAuth);
    }

    @Bean
    public ManageMerchantApplicationUseCase manageMerchantApplicationUseCase(
            MerchantProfileRepositoryPort repository,
            KeycloakAuthPort keycloakAuth) {
        return new ManageMerchantApplicationUseCase(repository, keycloakAuth);
    }

    @Bean
    public ManageShipperApplicationUseCase manageShipperApplicationUseCase(
            ShipperProfileRepositoryPort repository,
            KeycloakAuthPort keycloakAuth) {
        return new ManageShipperApplicationUseCase(repository, keycloakAuth);
    }
}
