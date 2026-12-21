package com.example.service.controller;

//import ch.qos.logback.core.model.Model;
import com.example.service.constant.UrlConstant;
import com.example.service.dto.request.*;
import com.example.service.dto.response.*;
import com.example.service.entity.Song;
import com.example.service.entity.SongDocument;
import com.example.service.entity.User;
import com.example.service.repository.PasswordResetTokenRepository;
import com.example.service.repository.SongRepository;
import com.example.service.repository.SongSearchRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.*;
//import com.example.service.service.impl.EmailService;
import com.example.service.service.impl.JwtServiceImpl;
import io.minio.MinioClient;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;


import java.util.*;

@RestController
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongService songService;


    @Autowired
    private RedisTemplate<String, Object> redis;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

//    @Autowired
//    private MusicService musicService;

    @Autowired
    private AuthService authService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    JwtServiceImpl jwtService;


    @Autowired
    private EmailService mailService;

    @Autowired
    private final MinioClient minioClient;

    public UserController(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

//    @Autowired
//    private JamendoService jamendoService;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private SongSearchRepository songSearchRepository;


    @Autowired
    EmailService emailService;

    @PostMapping(UrlConstant.API_REGISTER)
    public Object createUser( @RequestBody UserCreatRequestDto req) {
        return userService.createUser(req);
    }


    @GetMapping(UrlConstant.UPLOAD_MINIO_URL)
    public ResponseEntity<UploadUrlResponseDto> getUploadUrl(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String fileName,
            @RequestParam(defaultValue = "false") boolean isThumbnail) throws Exception {

        return ResponseEntity.ok(
                songService.getUploadUrl(authHeader, fileName, isThumbnail)
        );
    }


    @PostMapping(UrlConstant.UPLOAD_MINIO_SAVE)
    public ResponseEntity<SaveSongResponseDto> save(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody SaveSongRequestDto request) {

        return ResponseEntity.ok(
                songService.saveSong(request)
        );
    }

    @PutMapping(UrlConstant.UPDATE_DB_HLS)
    public ResponseEntity<?> updateHls(
            @RequestParam UUID songUuid,
            @RequestParam String hlsUrl,
            @RequestParam Long duration, // 🔥 Đón thêm tham số duration gửi từ HLS Server về
            HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null) {
            ip = request.getRemoteAddr();
        }

        System.out.println("CALLBACK FROM IP: " + ip);

        if (!isAllowedIp(ip)) {
            return ResponseEntity
                    .status(403)
                    .body("Forbidden IP: " + ip);
        }

        Song song = songRepository.findByUuid(songUuid)
                .orElseThrow(() ->
                        new RuntimeException("Song not found"));

        song.setHlsUrl(hlsUrl);
        song.setDuration(duration); // 🔥 LƯU THỜI LƯỢNG CHUẨN XÁC VÀO DATABASE
        song.setStatus("READY");

        songRepository.save(song);

        return ResponseEntity.ok("updated");
    }


    private boolean isAllowedIp(String ip) {

        return ip.equals("127.0.0.1")   // localhost
                || ip.equals("::1")         // IPv6 localhost
                || ip.equals("61.106.158.190") // IP server HLS
                || ip.equals("61.106.157.117") //IP server HLS
                || ip.equals("61.106.148.251"); //IP server HLS
    }
    @CrossOrigin("*")
    @GetMapping(UrlConstant.GET_FILE_LIST)
    public ResponseEntity<List<SongResponseDto>> getAll() {
        return ResponseEntity.ok(songService.listSongs());
    }

    @CrossOrigin("*")
    @GetMapping(UrlConstant.API_GET_SONGS_ID)
    public ResponseEntity<List<SongResponseDto>> getSongsByUserId(@PathVariable Long userId) {

        return ResponseEntity.ok(songService.getSongsByUserId(userId));
    }

    @DeleteMapping(UrlConstant.API_DELETE_ID)
    public ResponseEntity<?> deleteSong(@PathVariable Long id,
                                        HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("No token");
        }

        songService.deleteSong(authHeader, id);

        return ResponseEntity.ok("Deleted");
    }


    @GetMapping(UrlConstant.PLAY_UUID)
    public ResponseEntity<?> playHls(@PathVariable UUID uuid) {

        Song song = songRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy song"));

        if (song.getHlsUrl() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Video đang xử lý"
            ));
        }

        Map<String, Object> response = new HashMap<>();

        response.put("uuid", song.getUuid());
        response.put("title", song.getTitle());
        response.put("hlsUrl", song.getHlsUrl());
        response.put("status", song.getStatus());
        response.put("duration", song.getDuration());
        response.put("userUuid", song.getUser().getUuid());
        response.put("views", song.getViews());
        response.put("creatAt", song.getCreatedAt());
        response.put("visibility", song.getVisibility());
        response.put("description", song.getDescription());
        response.put("creater", song.getUser().getUsername());
        response.put("followers", song.getUser().getFollowersCount());
        response.put("avatarUrl", song.getUser().getAvatarUrl());

        return ResponseEntity.ok(response);
    }

    @GetMapping(UrlConstant.API_PROFILE)
    public ResponseEntity<UserProfileResponseDto> getProfile() {

        return ResponseEntity.ok(
                userService.getProfile()
        );
    }


    @GetMapping(UrlConstant.API_UPLOAD_AVATAR)
    public ResponseEntity<?> getUploadAvatarUrl(
            @RequestParam String fileName) throws Exception {

        UploadUrlResponseDto res =
                songService.getUploadAvatarUrl(fileName);

        return ResponseEntity.ok(res);
    }

    @PostMapping(UrlConstant.API_SAVE_AVATAR)
    public ResponseEntity<?> saveAvatar(
            @RequestBody Map<String, String> body) {

        songService.saveAvatar(body.get("objectName"));

        return ResponseEntity.ok("Saved avatar");
    }


    @GetMapping(UrlConstant.SEARCH)
    public List<SongResponseDto> search(@RequestParam String keyword) {

        List<SongDocument> docs = songSearchRepository.searchFuzzy(keyword);

        List<Long> ids = docs.stream()
                .map(SongDocument::getId)
                .toList();

        List<Song> songs = songRepository.findAllById(ids);

        return songs.stream().map(song -> {
            SongResponseDto dto = new SongResponseDto();

            dto.setTitle(song.getTitle());
            dto.setThumbnailUrl(song.getThumbnailUrl());

            if (song.getUser() != null) {
                dto.setUsername(song.getUser().getUsername());
                dto.setAvatarUrl(song.getUser().getAvatarUrl());
            }

            return dto;
        }).toList();
    }

    @GetMapping(UrlConstant.GET_USER_PROFILE)
    public ResponseEntity<UserProfileResponseDto> getProfile(@PathVariable("uuid") UUID uuid) { // 🔥 Thêm hẳn chỉ định "uuid" vào đây cho chắc chắn
        // Truyền biến uuid vào hàm Service
        UserProfileResponseDto profile = songService.getUserProfile(uuid);
        return ResponseEntity.ok(profile);
    }



    @PostMapping(UrlConstant.FORGOT_PASSWORD)
    public ResponseEntity<ForgotPasswordResponseDto> forgotPassword(
            @RequestBody ForgotPasswordRequestDto request) {

        return ResponseEntity.ok(authService.forgotPassword(request));
    }



    @PostMapping(UrlConstant.RESET_PASSWORD)
    public ResponseEntity<ResetPasswordResponseDto> resetPassword(
            @RequestBody ResetPasswordRequestDto request) {

        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @PutMapping(UrlConstant.UPDATE_USERNAME)
    public ResponseEntity<?> updateUsername(@RequestBody UpdateUsernameRequestDto req) {
//        call service work
        UserResponseDto response = userService.updateUsername(req.getNewUsername());

//        return result
        return ResponseEntity.ok(response);
    }



    // API Follow:
    @PostMapping(UrlConstant.SUBSCRIBE)
    public ResponseEntity<?> subscribe(@PathVariable Long creatorId) {
        subscriptionService.subscribe(creatorId);
        System.out.println("CREATOR ID = " + creatorId);
        return ResponseEntity.ok("Subscribe success");
    }

    // API Unfollow:
    @DeleteMapping(UrlConstant.UNSUBSCRIBE)
    public ResponseEntity<?> unsubscribe(@PathVariable Long creatorId) {
        subscriptionService.unsubscribe(creatorId);
        return ResponseEntity.ok("Unsubscribe success");
    }


    @PutMapping(UrlConstant.UPDATE_PASSWORD)
    public ResponseEntity<?> updatePassword(@RequestBody UpdatePasswordRequestDto req) {
        // Gọi trực tiếp xuống Service để xử lý toàn bộ logic và bảo mật
        userService.updatePassword(req);

        // Trả về thông báo thành công
        return ResponseEntity.ok("Password updated successfully");
    }

}
