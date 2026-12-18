package com.example.service.entity;

import com.example.service.enums.Visibility;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "uuid",
            unique = true,
            nullable = false,
            updatable = false
    )
    private UUID uuid;

    @PrePersist
    public void prePersist() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @Column(name = "title")
    private String title;

    @Column(name = "description", columnDefinition = "LONGTEXT")
    private String description;


    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "size")
    private Long size;

    @Column(name = "duration")
    private Long duration;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "creat_at")
    private LocalDateTime createdAt;

    @Column(name = "views")
    private int views = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    private Visibility visibility = Visibility.PUBLIC;

    @Column(name = "status")
    private String status;

    @Column(name = "hls_url")
    private String hlsUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    public Song() {
    }

    public Song(Long id, UUID uuid, String title, String description, String fileName, String filePath, Long size, Long duration, String contentType, LocalDateTime createdAt, int views, Visibility visibility, String status, String hlsUrl, User user, String thumbnailUrl) {
        this.id = id;
        this.uuid = uuid;
        this.title = title;
        this.description = description;
        this.fileName = fileName;
        this.filePath = filePath;
        this.size = size;
        this.duration = duration;
        this.contentType = contentType;
        this.createdAt = createdAt;
        this.views = views;
        this.visibility = visibility;
        this.status = status;
        this.hlsUrl = hlsUrl;
        this.user = user;
        this.thumbnailUrl = thumbnailUrl;
    }
}