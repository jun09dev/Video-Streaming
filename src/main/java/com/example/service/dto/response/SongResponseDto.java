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

//    private Long userId;

    private int views;

    private Long duration;

    private LocalDateTime createdAt;

    private String status;
    private UUID uuid;

    private String username;
    private String avatarUrl;

    //thêm thumbnail
    private String thumbnailUrl;

    public SongResponseDto() {
    }

    //constructor chính
    public SongResponseDto(Song song) {
//        this.id = song.getId();
        this.duration = song.getDuration();
        this.title = song.getTitle();
        this.hlsUrl = song.getHlsUrl();
        this.views = song.getViews();
        this.uuid = song.getUuid();

        this.createdAt = song.getCreatedAt();

        this.status = song.getStatus();

        if (song.getUser() != null) {
            this.username = song.getUser().getUsername();
            this.avatarUrl = song.getUser().getAvatarUrl();
        }

        this.thumbnailUrl = song.getThumbnailUrl();
    }

    public SongResponseDto(String title, String hlsUrl, int views, Long duration, LocalDateTime createdAt, String status, UUID uuid, String username, String avatarUrl, String thumbnailUrl) {
        this.title = title;
        this.hlsUrl = hlsUrl;
        this.views = views;
        this.duration = duration;
        this.createdAt = createdAt;
        this.status = status;
        this.uuid = uuid;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.thumbnailUrl = thumbnailUrl;
    }
}