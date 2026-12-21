package com.example.service.dto.request;

import lombok.Data;

@Data
public class UpdatePasswordRequestDto {
    private String oldPassword;
    private String newPassword;
}