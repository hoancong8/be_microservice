package com.example.userservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String keycloakId;

    private String fullName;

    private String phone;

    private String defaultAddress;

    @Column(nullable = false)
    private Integer points = 0;

    @Column(nullable = false)
    private String tier = "STANDARD";
}
