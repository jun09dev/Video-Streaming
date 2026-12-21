package com.example.service.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
public class UserResponseDto {

    private UUID uuid;
    private String username;
    private String email;

    public UserResponseDto() {
    }

    public UserResponseDto(UUID uuid, String username, String email) {
        this.uuid = uuid;
        this.username = username;
        this.email = email;
    }
}
