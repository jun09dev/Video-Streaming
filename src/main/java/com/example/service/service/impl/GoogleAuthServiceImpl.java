package com.example.service.service.impl;

import com.example.service.dto.response.IpLocationResponseDto;
import com.example.service.entity.User;
import com.example.service.entity.UserStatus;
import com.example.service.repository.UserRepository;
import com.example.service.service.EmailService;
import com.example.service.service.GeoLocationService;
import com.example.service.service.GoogleAuthService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class GoogleAuthServiceImpl implements GoogleAuthService {

    // 🔥 Cho phép nhiều client (web + mobile nếu có)
    private final String[] CLIENT_IDS = {
            "729007110285-4js4oqn73ncitsmeh3l2ou7h2umj490e.apps.googleusercontent.com",
            "904543315574-3fnld2pil11ifai0r3v5fk5jfb5lpcom.apps.googleusercontent.com",
            // thêm web nếu cần
            // "WEB_CLIENT_ID"
    };

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtServiceImpl jwtService;

    @Autowired
    private GeoLocationService geoLocationService;

    @Autowired
    private EmailService emailService;


    @Override
    public String loginWithGoogle(String idTokenString, String ip, HttpServletRequest request) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance()
            )
                    .setAudience(Arrays.asList(CLIENT_IDS))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);

            if (idToken == null) {
                throw new RuntimeException("Invalid Google token (verify returned null)");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            String issuer = payload.getIssuer();
            if (!"accounts.google.com".equals(issuer) &&
                    !"https://accounts.google.com".equals(issuer)) {
                throw new RuntimeException("Invalid issuer: " + issuer);
            }

            String email = payload.getEmail();
            String googleId = payload.getSubject();

            // 🔥 Lấy Tên và Ảnh từ Google Payload
            String fullName = (String) payload.get("name");
            String pictureUrl = (String) payload.get("picture");

            // 1. Tìm hoặc Tạo User mới (Chỉ chạy vào đây ở LẦN ĐẦU ĐĂNG NHẬP)
            User user = userRepository.findByEmail(email).orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);

                // Gán Username từ Google (nếu không có thì lấy tên từ Email)
                if (fullName != null && !fullName.trim().isEmpty()) {
                    newUser.setUsername(fullName);
                } else {
                    newUser.setUsername(email.split("@")[0]);
                }

                // Gán Avatar URL từ Google
                newUser.setAvatarUrl(pictureUrl);

                newUser.setProvider("GOOGLE");
                newUser.setProviderId(googleId);
                newUser.setRole("ROLE_USER"); // Role mặc định
                newUser.setStatus(UserStatus.ACTIVE); // Chuyển trạng thái ACTIVE luôn vì Google đã verify Email rồi

                return userRepository.save(newUser);
            });

            // 2. Logic Cảnh báo Đăng nhập (IP / Device mới)
            String userAgent = request.getHeader("User-Agent");
            boolean isNewIp = user.getLastLoginIp() == null || !user.getLastLoginIp().equals(ip);
            boolean isNewDevice = user.getLastUserAgent() == null || !user.getLastUserAgent().equals(userAgent);

            if (isNewIp || isNewDevice) {
                try {
                    IpLocationResponseDto locationDto = geoLocationService.getLocationByIp(ip);
                    String location = geoLocationService.buildLocationString(locationDto);
                    String mapUrl = geoLocationService.buildGoogleMapUrl(locationDto);
                    String isp = locationDto != null ? locationDto.getIsp() : "Unknown";

                    emailService.sendLoginAlertEmail(
                            user.getEmail(),
                            user.getUsername(),
                            ip,
                            location,
                            mapUrl,
                            isp
                    );
                } catch (Exception e) {
                    // Log lỗi mail, không ngắt luồng login
                }
            }

            // Cập nhật thông tin đăng nhập cuối
            user.setLastLoginIp(ip);
            user.setLastUserAgent(userAgent);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            // 3. Tạo System JWT Token
            Map<String, Object> claims = new HashMap<>();
            claims.put("email", user.getEmail());
            claims.put("role", user.getRole());
            claims.put("uuid", user.getUuid());

            return jwtService.generateToken(claims);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Google verify failed: " + e.getMessage());
        }
    }
}