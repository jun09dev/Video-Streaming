package com.example.service.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveSongResponseDto {

    private Long id;

    private String title;

    private String fileName;

    private String filePath;

    private String contentType;

    private Long size;

    private Long duration;

    private Long userId;
    // Thêm thumbnail
    private String thumbnailUrl;

    public SaveSongResponseDto() {
    }


    public SaveSongResponseDto(Long id, String title, String fileName, String filePath, String contentType, Long size, Long duration, Long userId, String thumbnailUrl) {
        this.id = id;
        this.title = title;
        this.fileName = fileName;
        this.filePath = filePath;
        this.contentType = contentType;
        this.size = size;
        this.duration = duration;
        this.userId = userId;
        this.thumbnailUrl = thumbnailUrl;
    }
}
