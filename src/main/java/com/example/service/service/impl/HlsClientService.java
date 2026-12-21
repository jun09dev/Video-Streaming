package com.example.service.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
public class HlsClientService {

    @Autowired
    private RestTemplate restTemplate;

    // Nhớ thêm @EnableAsync ở class MainApplication của bạn nhé
    @Async
    public void callHlsAsync(UUID songUuid) {
        try {
            // Thay đổi IP/Port của HLS Server cho đúng thực tế
            String url = "http://61.106.158.190:8081/hls/process?songUuid=" + songUuid;
//            String url = "http://localhost:8081/hls/process?songUuid=" + songUuid;

            // Gọi sang HLS server. Vì HLS Server giờ đã là Async nên hàm này sẽ phản hồi rất nhanh
            restTemplate.postForObject(url, null, String.class);

        } catch (Exception e) {
            System.err.println("Lỗi khi gọi HLS Server cho song: " + songUuid);
            e.printStackTrace();
        }
    }
}


//String url = "http://localhost:8081/hls/process?file=" + encoded + "&songId=" + songId;
////                String url = "http://61.106.157.117:8080/hls/process?file=" + encoded + "&songId=" + songId;
//String url = "http://61.106.158.190:8081/hls/process?file=" + encoded + "&songId=" + songId;