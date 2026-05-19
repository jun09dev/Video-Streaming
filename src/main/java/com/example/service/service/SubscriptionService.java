package com.example.service.service;

public interface SubscriptionService {

    void subscribe(Long creatorId);

    void unsubscribe(Long creatorId);
}
