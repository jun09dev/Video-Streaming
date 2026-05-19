package com.example.service.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
public class UserResponseDto {

    private String uuid = UUID.randomUUID().toString();
    private String username;
    private String email;

    public UserResponseDto() {
    }

    public UserResponseDto(String uuid, String username, String email) {
        this.uuid = uuid;
        this.username = username;
        this.email = email;
    }
}
