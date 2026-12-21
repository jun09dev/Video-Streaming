package com.example.service.service;

import com.example.service.dto.request.SaveSongRequestDto;
import com.example.service.dto.response.*;
import com.example.service.entity.Song;

import java.util.List;
import java.util.UUID;

public interface SongService {
    SaveSongResponseDto saveSong(SaveSongRequestDto request);

//    UploadUrlResponseDto getUploadUrl(String authHeader, String fileName) throws Exception;

    UploadUrlResponseDto getUploadUrl(String authHeader, String fileName, boolean isThumbnail) throws Exception;


    List<SongResponseDto> listSongs();

    UploadUrlResponseDto getUploadAvatarUrl(String fileName) throws Exception;

    void saveAvatar(String objectName);

    List<SongResponseDto> getSongsByUserId(Long userId);

    void deleteSong(String authHeader, Long songId);

    UserProfileResponseDto getUserProfile(UUID uuid);

    SongInternalResponseDto getSongForHls(
            String internalKey,
            UUID songUuid
    );
}
