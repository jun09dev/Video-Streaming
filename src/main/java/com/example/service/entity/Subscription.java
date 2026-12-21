package com.example.service.entity;

import com.example.service.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "subscriptions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_subscriber_creator",
                        columnNames = {"subscriber_id", "creator_id"}
                )
        }
)
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    Người follow
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "subscriber_id",
            nullable = false
    )
    private User subscriber;

//    Người được follow
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "creator_id",
            nullable = false
    )
    private User creator;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}