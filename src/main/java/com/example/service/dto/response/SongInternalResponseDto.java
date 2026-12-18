package com.example.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class SongInternalResponseDto {

    private UUID uuid;

    private String filePath;
}