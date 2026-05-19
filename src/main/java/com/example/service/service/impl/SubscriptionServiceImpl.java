package com.example.service.service.impl;

import com.example.service.entity.Subscription;
import com.example.service.entity.User;
import com.example.service.entity.SubscriptionStatus;
import com.example.service.repository.SubscriptionRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Override
    @Transactional
    public void subscribe(Long creatorId) {
        // lấy email/username từ JWT đã được xác thực trong SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        // tìm User thực hiện follow (Subscriber)
        User subscriber = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // tìm User được follow (Creator)
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        // kiểm tra logic: không tự follow chính mình
        if (subscriber.getId().equals(creator.getId())) {
            throw new RuntimeException("Cannot subscribe yourself");
        }

        // kiểm tra xem đã follow chưa
        if (subscriptionRepository.existsBySubscriberAndCreator(subscriber, creator)) {
            throw new RuntimeException("Already subscribed");
        }

        // 6. Tạo và lưu bản ghi follow mới
        Subscription subscription = new Subscription();
        subscription.setSubscriber(subscriber);
        subscription.setCreator(creator);
        subscription.setStatus("ACTIVE");
        subscriptionRepository.save(subscription);

//        cập nhật Counter cho cả 2 bên
        creator.setFollowersCount(creator.getFollowersCount() + 1);
        subscriber.setFollowingCount(subscriber.getFollowingCount() + 1);

        userRepository.save(creator);
        userRepository.save(subscriber);
    }

    @Override
    @Transactional
    public void unsubscribe(Long creatorId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User subscriber = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        // tìm bản ghi follow hiện tại
        Subscription subscription = subscriptionRepository
                .findBySubscriberAndCreator(subscriber, creator)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        // xóa bản ghi
        subscriptionRepository.delete(subscription);

        // giảm counter (đảm bảo không xuống dưới 0)
        creator.setFollowersCount(Math.max(0, creator.getFollowersCount() - 1));
        subscriber.setFollowingCount(Math.max(0, subscriber.getFollowingCount() - 1));

        userRepository.save(creator);
        userRepository.save(subscriber);
    }
}