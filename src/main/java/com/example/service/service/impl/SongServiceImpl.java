package com.example.service.service.impl;

import com.example.service.dto.request.SaveSongRequestDto;
import com.example.service.dto.response.*;
import com.example.service.entity.Song;
import com.example.service.entity.SongDocument;
import com.example.service.entity.User;
import com.example.service.enums.Visibility;
import com.example.service.repository.SongRepository;
import com.example.service.repository.SongSearchRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.JwtService;
import com.example.service.service.SongService;
import com.example.service.service.UserService;
import com.example.service.config.MinioProperties;
import com.google.api.client.util.Value;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import jakarta.transaction.Transactional;
import org.mp4parser.boxes.iso14496.part12.MovieHeaderBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import org.mp4parser.IsoFile;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SongServiceImpl implements SongService {

    @Value("${internal.api-key}")
    private String internalApiKey;

    @Autowired
    private JwtService jwtService;
    @Autowired
    private SongRepository songRepository;
    @Autowired
    private MinioClient minioClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HlsClientService hlsClientService;

    @Autowired
    private SongSearchRepository songSearchRepository;

    @Autowired
    private MinioProperties minioProperties;


    @Transactional
    @Override
    public SaveSongResponseDto saveSong(SaveSongRequestDto req) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized");
        }

        String uuid = authentication.getName();

        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        String fileName = req.getObjectName()
                .substring(req.getObjectName().lastIndexOf("/") + 1);

        String defaultTitle = fileName.contains("_")
                ? fileName.substring(fileName.lastIndexOf("_") + 1)
                .replaceFirst("\\.[^.]+$", "")
                : fileName.replaceFirst("\\.[^.]+$", "");

        Song song = new Song();

        // Title người dùng nhập, nếu không nhập thì lấy từ tên file
        song.setTitle(
                req.getTitle() != null && !req.getTitle().isBlank()
                        ? req.getTitle()
                        : defaultTitle
        );

        // Description
        song.setDescription(req.getDescription());

        // Visibility
        if (req.getVisibility() != null) {
            song.setVisibility(req.getVisibility());
        }

        song.setFileName(fileName);
        song.setFilePath(req.getObjectName());
        song.setContentType(req.getContentType());
        song.setSize(req.getSize());
        song.setUser(user);

        if (req.getThumbnailObjectName() != null
                && !req.getThumbnailObjectName().isEmpty()) {

            String thumbnailUrl =
                    "https://minio01.beatmusic.click/bucket-jun09dev/"
                            + req.getThumbnailObjectName();

            song.setThumbnailUrl(thumbnailUrl);
        }

        // =========================================================================
        // 🚀 ĐÃ TINH CHỈNH: GÁN MẶC ĐỊNH = 0. DURATION SẼ ĐƯỢC CẬP NHẬT QUA CALLBACK TỪ HLS SERVER
        // =========================================================================
        song.setDuration(0L);
        // =========================================================================

        Song saved = songRepository.save(song);

        // Elasticsearch
        SongDocument doc = new SongDocument();
        doc.setId(saved.getId());
        doc.setTitle(saved.getTitle());
        doc.setArtist(saved.getUser().getUsername());
        doc.setThumbnailUrl(saved.getThumbnailUrl());

        songSearchRepository.save(doc);

        // Sử dụng TransactionSynchronization để trì hoãn việc gọi HLS Server cho đến khi DB COMMIT thành công
        final UUID targetUuid = saved.getUuid();
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        // Khối lệnh này chỉ chạy khi DB đã thực sự lưu cứng bản ghi
                        hlsClientService.callHlsAsync(targetUuid);
                    }
                }
        );

        SaveSongResponseDto res = new SaveSongResponseDto();
        res.setId(saved.getId());
        res.setTitle(saved.getTitle());
        res.setFileName(saved.getFileName());
        res.setFilePath(saved.getFilePath());
        res.setContentType(saved.getContentType());
        res.setSize(saved.getSize());
        res.setUserId(saved.getUser().getId());
        res.setThumbnailUrl(saved.getThumbnailUrl());
        res.setDuration(saved.getDuration()); // Ban đầu trả về 0 cho client, client sẽ nhận cập nhật khi status chuyển READY

        return res;
    }


    @Override
    public UploadUrlResponseDto getUploadUrl(String authHeader, String fileName, boolean isThumbnail) throws Exception {

        // Check authentication
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized login first");
        }

        // Lấy UUID từ JWT
        String uuid = authentication.getName();

// Tìm user theo UUID
        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate now = LocalDate.now();

        String year = String.valueOf(now.getYear());
        String month = String.format("%02d", now.getMonthValue());
        String day = String.format("%02d", now.getDayOfMonth());

        String timestamp = String.valueOf(System.currentTimeMillis());

        String objectName;

        if (isThumbnail) {

            objectName = String.format(
                    "users/%s/thumbnailmusic/%s_%s",
                    user.getUuid(),
                    timestamp,
                    fileName
            );

        } else {

            String videoId = "vid_" + System.currentTimeMillis();

            objectName = String.format(
                    "users/%s/%s/%s/%s/%s/%s_%s",
                    user.getUuid(),
                    year,
                    month,
                    day,
                    videoId,
                    timestamp,
                    fileName
            );
        }

        String url = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.PUT)
                        .bucket("bucket-jun09dev")
                        .object(objectName)
                        .expiry(60 * 10)
                        .build()
        );

        return new UploadUrlResponseDto(url, objectName);
    }

    @Override
    public UploadUrlResponseDto getUploadAvatarUrl(String fileName) throws Exception {

        // Check authentication
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized login first");
        }

        // Lấy UUID từ JWT
        String uuid = authentication.getName();

        // Tìm user theo UUID
        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate file
        String lower = fileName.toLowerCase().trim();

        if (!lower.endsWith(".png")
                && !lower.endsWith(".jpg")
                && !lower.endsWith(".jpeg")) {

            throw new RuntimeException("Only PNG, JPG, JPEG are allowed");
        }

        // Object name
        String timestamp = String.valueOf(System.currentTimeMillis());

        String objectName = String.format(
                "users/%s/photoprofile/%s_%s",
                user.getUuid(),
                timestamp,
                fileName
        );

        // Presigned URL
        String url = minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.PUT)
                        .bucket("bucket-jun09dev")
                        .object(objectName)
                        .expiry(60 * 10)
                        .build()
        );

        return new UploadUrlResponseDto(url, objectName);
    }

    @Transactional
    @Override
    public void saveAvatar(String objectName) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized");
        }

        String uuid = authentication.getName();

        User user = userRepository.findByUuid(UUID.fromString(uuid))
                .orElseThrow(() -> new RuntimeException("User not found"));

        String fileUrl =
                "https://minio01.beatmusic.click/bucket-jun09dev/"
                        + objectName;

        user.setAvatarUrl(fileUrl);

        userRepository.save(user);
    }

    @Override
    public List<SongResponseDto> getSongsByUserId(Long userId) {

        List<Song> songs = songRepository.findByUserIdWithUser(userId);

        return songs.stream()
                .map(SongResponseDto::new)
                .toList();
    }

    @Override
    public void deleteSong(String authHeader, Long songId) {

        // ===== 1. lấy userId từ JWT =====
        String token = authHeader.substring(7);
        Long userId = jwtService.getUserIdFromToken(token);

        // ===== 2. tìm song =====
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        // ===== 3. check quyền =====
        if (!song.getUser().getId().equals(userId)) {
            throw new RuntimeException("Không có quyền xoá");
        }

        try {

            // ===== 4. xoá RAW file =====
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket("bucket-jun09dev")
                            .object(song.getFilePath()) // users/.../file.mov
                            .build()
            );

            // ===== 5. xoá HLS folder =====
            deleteHlsFolder(song.getHlsUrl());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi xoá file MinIO");
        }

        // ===== 6. xoá DB =====
        songRepository.delete(song);
    }
    private void deleteHlsFolder(String hlsUrl) throws Exception {

        if (hlsUrl == null) return;

        // ví dụ:
        // https://minio/.../hls-video/users/32/.../master.m3u8

        String objectPath = hlsUrl.split(".click/")[1];
        // → hls-video/users/32/.../master.m3u8

        String folderPath = objectPath.substring(0, objectPath.lastIndexOf("/") + 1);

        Iterable<Result<Item>> objects = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket("hls-video")
                        .prefix(folderPath)
                        .recursive(true)
                        .build()
        );

        for (Result<Item> result : objects) {
            Item item = result.get();

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket("hls-video")
                            .object(item.objectName())
                            .build()
            );
        }
    }

    private String extractPrefixFromHls(String hlsUrl) {
        int index = hlsUrl.indexOf("hls-video/");
        return hlsUrl.substring(index + "hls-video/".length(), hlsUrl.lastIndexOf("/"));
    }

    @Override
    public List<SongResponseDto> listSongs() {

        List<Song> songs =
                songRepository.findAllWithUser(Visibility.PUBLIC);

        return songs.stream()
                .map(SongResponseDto::new)
                .toList();
    }

    @Override
    public UserProfileResponseDto getUserProfile(UUID uuid) {

        // 1. Kiểm tra trạng thái đăng nhập từ Security Context (Giống hàm lấy link upload avatar)
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentLoggedInUserUuid = null;

        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            // Lấy UUID của tài khoản đang thực hiện gửi request từ JWT
            currentLoggedInUserUuid = authentication.getName();
        }

        // 2. Tìm thông tin User của Profile đang được mở ra xem
        User targetUser = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("User không tồn tại trên hệ thống"));

        // 3. Lấy tất cả video thuộc sở hữu của User này từ cơ sở dữ liệu
        List<Song> allSongs = songRepository.findByUserId(uuid);
        List<Song> filteredSongs;

        // 4. Kiểm tra quyền "Chính chủ" để lọc dữ liệu hiển thị phù hợp
        if (currentLoggedInUserUuid != null && currentLoggedInUserUuid.equals(uuid.toString())) {
            // LÀ CHÍNH CHỦ: Đăng nhập khớp với Profile đang xem -> Hiển thị trọn vẹn (PUBLIC, PRIVATE, UNLISTED)
            filteredSongs = allSongs;
        } else {
            // KHÔNG PHẢI CHÍNH CHỦ: Khách vãng lai hoặc User khác -> Chỉ hiển thị video ở chế độ PUBLIC
            filteredSongs = allSongs.stream()
                    .filter(song -> song.getVisibility() == Visibility.PUBLIC) // 🔥 Dùng toán tử == ở đây
                    .collect(Collectors.toList());
        }

        // 5. Trả về đối tượng ResponseDTO tổng hợp bao gồm cả thông tin User lẫn danh sách video đã qua bộ lọc
        return new UserProfileResponseDto(targetUser, filteredSongs);
    }

    @Override
    public SongInternalResponseDto getSongForHls(
            String internalKey,
            UUID songUuid
    ) {

        if (!internalApiKey.equals(internalKey)) {
            throw new RuntimeException("Forbidden");
        }

        Song song = songRepository.findByUuid(songUuid)
                .orElseThrow(() ->
                        new RuntimeException("Song not found"));

        return new SongInternalResponseDto(
                song.getUuid(),
                song.getFilePath()
        );
    }
}
