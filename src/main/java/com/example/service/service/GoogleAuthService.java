package com.example.service.service;

import com.example.service.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface GoogleAuthService {
    // Cập nhật kiểu trả về thành String (JWT Token) thay vì User
    String loginWithGoogle(String idToken, String ip, HttpServletRequest request);
}
