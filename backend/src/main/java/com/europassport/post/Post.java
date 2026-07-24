package com.europassport.post;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String countryCode;

    private Long userId;

    private String author;

    private String title;

    @Column(length = 2000)
    private String content;

    @Enumerated(EnumType.STRING)
    private TransportMode transportMode;

    private Instant createdAt;

    private int likeCount = 0;

    protected Post() {
    }

    public Post(String countryCode, Long userId, String author, String title,
                String content, TransportMode transportMode) {
        this.countryCode = countryCode;
        this.userId = userId;
        this.author = author;
        this.title = title;
        this.content = content;
        this.transportMode = transportMode;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public Long getUserId() {
        return userId;
    }

    public String getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public TransportMode getTransportMode() {
        return transportMode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void like() {
        this.likeCount++;
    }
}
