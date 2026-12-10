package com.example.userservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String keycloakId;
    private String fullName;
    private String phone;
    private String defaultAddress;
    private Integer points = 0;
    private String tier = "STANDARD";

    public static User createInitial(String keycloakId, String fullName) {
        return new User(null, keycloakId, fullName, null, null, 0, "STANDARD");
    }

    public void updateProfile(String fullName, String phone, String defaultAddress) {
        this.fullName = fullName;
        this.phone = phone;
        this.defaultAddress = defaultAddress;
    }
}
