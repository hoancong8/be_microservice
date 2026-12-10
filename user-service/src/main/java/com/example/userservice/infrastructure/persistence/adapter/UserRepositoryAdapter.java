package com.example.userservice.infrastructure.persistence.adapter;

import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.domain.model.User;
import com.example.userservice.infrastructure.persistence.entity.UserJpaEntity;
import com.example.userservice.infrastructure.persistence.repository.SpringDataUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository springDataRepository;

    @Override
    public Optional<User> findByKeycloakId(String keycloakId) {
        return springDataRepository.findByKeycloakId(keycloakId).map(this::toDomain);
    }

    @Override
    public User save(User user) {
        UserJpaEntity saved = springDataRepository.save(toEntity(user));
        return toDomain(saved);
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getKeycloakId(),
                entity.getFullName(),
                entity.getPhone(),
                entity.getDefaultAddress(),
                entity.getPoints(),
                entity.getTier()
        );
    }

    private UserJpaEntity toEntity(User domain) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(domain.getId());
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setFullName(domain.getFullName());
        entity.setPhone(domain.getPhone());
        entity.setDefaultAddress(domain.getDefaultAddress());
        entity.setPoints(domain.getPoints());
        entity.setTier(domain.getTier());
        return entity;
    }
}
