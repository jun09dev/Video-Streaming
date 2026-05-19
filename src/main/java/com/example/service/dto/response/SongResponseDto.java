package com.example.service.dto.response;

import com.example.service.entity.Song;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class SongResponseDto {

//    private Long id;
    private String title;
    private String hlsUrl;

    private Long userId;

    private int views;

    private LocalDateTime createdAt;

    private String status;
    private String uuid = UUID.randomUUID().toString();

    private String username;
    private String avatarUrl;

    //thêm thumbnail
    private String thumbnailUrl;

    public SongResponseDto() {
    }

    //constructor chính
    public SongResponseDto(Song song) {
//        this.id = song.getId();
        this.title = song.getTitle();
        this.hlsUrl = song.getHlsUrl();
        this.views = song.getViews();
        this.uuid = song.getUuid();

        this.createdAt = song.getCreatedAt();

        this.status = song.getStatus();

        if (song.getUser() != null) {
            this.userId = song.getUser().getId();
            this.username = song.getUser().getUsername();
            this.avatarUrl = song.getUser().getAvatarUrl();
        }

        this.thumbnailUrl = song.getThumbnailUrl();
    }

    public SongResponseDto(String title, String hlsUrl,
                           Long userId,
                           String username, String avatarUrl, String thumbnailUrl) {
//        this.id = id;
        this.title = title;
        this.hlsUrl = hlsUrl;
        this.userId = userId;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.thumbnailUrl = thumbnailUrl;
    }

}