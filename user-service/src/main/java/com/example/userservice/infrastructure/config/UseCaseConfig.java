package com.example.userservice.infrastructure.config;

import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.application.usecase.GetOrCreateProfileUseCase;
import com.example.userservice.application.usecase.LoginUseCase;
import com.example.userservice.application.usecase.RegisterUserUseCase;
import com.example.userservice.application.usecase.UpdateProfileUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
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
}
