package com.example.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uuid", unique = true, nullable = false, updatable = false)
    private String uuid = UUID.randomUUID().toString();

    @Column(name = "username")
    private String username;

    @Column(name = "role")
    private String role;

    @Column(name = "password")
    private String password;

    @Column(name = "email")
    private String email;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "provider")
    private String provider;

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "followers_count", nullable = false)
    private Long followersCount = 0L;

    @Column(name = "following_count", nullable = false)
    private Long followingCount = 0L;

    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.PENDING;

    private String lastLoginIp;

    private String lastUserAgent;

//    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
//    private PasswordResetToken passwordResetToken;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<PasswordResetToken> passwordResetTokens;

    //1 user có nhiều song
    @OneToMany(mappedBy = "user")
    private List<Song> songs;

//    Người follow mình
    @OneToMany(mappedBy = "creator")
    private List<Subscription> followers;

//    Mình follow ai
    @OneToMany(mappedBy = "subscriber")
    private List<Subscription> following;

    public User() {
    }

    public User(Long id, String uuid, String username, String password, String email, String avatarUrl, String provider, String providerId, Long followersCount, Long followingCount, UserStatus status, String lastLoginIp, String lastUserAgent, List<PasswordResetToken> passwordResetTokens, List<Song> songs, List<Subscription> followers, List<Subscription> following) {
        this.id = id;
        this.uuid = uuid;
        this.username = username;
        this.password = password;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.provider = provider;
        this.providerId = providerId;
        this.followersCount = followersCount;
        this.followingCount = followingCount;
        this.status = status;
        this.lastLoginIp = lastLoginIp;
        this.lastUserAgent = lastUserAgent;
        this.passwordResetTokens = passwordResetTokens;
        this.songs = songs;
        this.followers = followers;
        this.following = following;
    }
}
