package com.example.service.dto.response;

import com.example.service.entity.Song;
import com.example.service.entity.User;
import com.example.service.entity.UserStatus;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class UserProfileResponseDto {

    private UUID uuid;
    private String email;
    private Long followingCount;
    private UserStatus status;
    private String username;
    private String avatarUrl;
    private Long followersCount;
    private String description;
    private List<SongResponseDto> songs;

    public UserProfileResponseDto() {
    }

    public UserProfileResponseDto(User user, List<Song> songList) {
        this.uuid = user.getUuid();
        this.email = user.getEmail();
        this.followingCount = user.getFollowingCount();
        this.status = user.getStatus();

        this.username = user.getUsername();
        this.avatarUrl = user.getAvatarUrl();
        this.followersCount = user.getFollowersCount();
        this.description = user.getDescription();

        this.songs = songList.stream().map(song -> {
            SongResponseDto dto = new SongResponseDto();

            dto.setTitle(song.getTitle());
            dto.setThumbnailUrl(song.getThumbnailUrl());
            dto.setHlsUrl(song.getHlsUrl());

            dto.setUuid(song.getUuid());
            dto.setViews(song.getViews());
            dto.setDuration(song.getDuration());
            dto.setCreatedAt(song.getCreatedAt());
            dto.setStatus(song.getStatus());

            dto.setUsername(user.getUsername());
            dto.setAvatarUrl(user.getAvatarUrl());

            return dto;
        }).toList();
    }

    public UserProfileResponseDto(
            String username,
            String avatarUrl,
            Long followersCount,
            String description,
            List<SongResponseDto> songs
    ) {
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.followersCount = followersCount;
        this.description = description;
        this.songs = songs;
    }

    public UserProfileResponseDto(
            UUID uuid,
            String username,
            String email,
            String avatarUrl,
            Long followersCount,
            Long followingCount,
            UserStatus status,
            String description,
            List<SongResponseDto> songs
    ) {
        this.uuid = uuid;
        this.username = username;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.followersCount = followersCount;
        this.followingCount = followingCount;
        this.status = status;
        this.description = description;
        this.songs = songs;
    }
}