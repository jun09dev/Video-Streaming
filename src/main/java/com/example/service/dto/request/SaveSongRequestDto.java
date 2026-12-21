package com.example.service.dto.request;

import com.example.service.enums.Visibility;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveSongRequestDto {

    private String objectName;

    private String contentType;

    private Long size;

    private String thumbnailObjectName; // file ảnh
    private String thumbnailContentType;
    private Long thumbnailSize;

    private String title;
    private String description;
    private Visibility visibility;

    public SaveSongRequestDto() {
    }

    public SaveSongRequestDto(String objectName, String contentType, Long size, String thumbnailObjectName, String thumbnailContentType, Long thumbnailSize, String title, String description, Visibility visibility) {
        this.objectName = objectName;
        this.contentType = contentType;
        this.size = size;
        this.thumbnailObjectName = thumbnailObjectName;
        this.thumbnailContentType = thumbnailContentType;
        this.thumbnailSize = thumbnailSize;
        this.title = title;
        this.description = description;
        this.visibility = visibility;
    }
}
