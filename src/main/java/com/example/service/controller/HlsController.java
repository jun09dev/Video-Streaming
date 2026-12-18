package com.example.service.controller;

import com.example.service.dto.response.SongInternalResponseDto;
import com.example.service.entity.Song;
import com.example.service.repository.SongRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class HlsController {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private UserRepository userRepository;


    @GetMapping("/internal/songs/{uuid}")
    public SongInternalResponseDto getSong(
            @PathVariable UUID uuid
    ) {

        Song song = songRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        return new SongInternalResponseDto(
                song.getUuid(),
                song.getFilePath()
        );
    }
}
