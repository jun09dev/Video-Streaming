package com.example.service.controller;

import com.example.service.constant.UrlConstant;
import com.example.service.dto.request.UserGoogleLoginRequestDto;
import com.example.service.dto.request.UserLoginRequestDto;
import com.example.service.entity.User;
import com.example.service.service.AuthService;
import com.example.service.service.GeoLocationService;
import com.example.service.service.GoogleAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private GoogleAuthService googleAuthService;

    @Autowired
    private GeoLocationService geoLocationService;

    @CrossOrigin("*")
    @PostMapping(UrlConstant.API_LOGIN)
    public String login(@RequestBody UserLoginRequestDto req, HttpServletRequest httpReq) {

        String ip = httpReq.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty()) {
            ip = httpReq.getRemoteAddr();
        }

        return authService.login(req, ip, httpReq);
    }

    @PostMapping(UrlConstant.API_LOGIN_GOOGLE)
    public ResponseEntity<?> loginGoogle(
            @RequestBody UserGoogleLoginRequestDto request,
            HttpServletRequest httpRequest) {

        // 1. Lấy địa chỉ IP của Client
        String ip = getClientIp(httpRequest);

        // 2. Gọi Service đăng nhập (lúc này trả về chuỗi JWT Token)
        String token = googleAuthService.loginWithGoogle(request.getIdToken(), ip, httpRequest);

        // 3. Trả về JWT Token dưới dạng JSON cho Client
        Map<String, String> response = new HashMap<>();
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    // Helper method để lấy IP chính xác (kể cả khi chạy qua Proxy/Nginx/Cloudflare)
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

}
