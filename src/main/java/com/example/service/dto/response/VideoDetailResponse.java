package com.example.service.dto.response;

public class VideoDetailResponse {
    private String title;
    private Long duration;
    private String thumbnailUrl;
    private String description;

    // Constructor không tham số
    public VideoDetailResponse() {}

    // Constructor đầy đủ tham số
    public VideoDetailResponse(String title, Long duration, String thumbnailUrl, String description) {
        this.title = title;
        this.duration = duration;
        this.thumbnailUrl = thumbnailUrl;
        this.description = description;
    }

    // Getters và Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Long getDuration() { return duration; }
    public void setDuration(Long duration) { this.duration = duration; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}