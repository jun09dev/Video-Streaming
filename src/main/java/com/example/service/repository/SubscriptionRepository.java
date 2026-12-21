package com.example.service.repository;

import com.example.service.entity.Subscription;
import com.example.service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // Kiểm tra xem đã follow chưa
    boolean existsBySubscriberAndCreator(User subscriber, User creator);

    // Tìm bản ghi để thực hiện Unfollow
    Optional<Subscription> findBySubscriberAndCreator(User subscriber, User creator);

}
