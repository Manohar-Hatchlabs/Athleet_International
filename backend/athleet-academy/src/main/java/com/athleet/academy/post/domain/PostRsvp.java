package com.athleet.academy.post.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "post_rsvp")
public class PostRsvp extends BaseEntity {

    @Column(name = "post_id", nullable = false, updatable = false)
    private UUID postId;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RsvpResponse response;

    @Column(name = "responded_at", nullable = false)
    private Instant respondedAt;

    protected PostRsvp() {
    }

    public PostRsvp(UUID postId, UUID userId, String userName, RsvpResponse response) {
        this.postId = postId;
        this.userId = userId;
        this.userName = userName;
        this.response = response;
        this.respondedAt = Instant.now();
    }

    public void updateResponse(String userName, RsvpResponse response) {
        this.userName = userName;
        this.response = response;
        this.respondedAt = Instant.now();
    }

    public UUID getPostId() { return postId; }
    public UUID getUserId() { return userId; }
    public String getUserName() { return userName; }
    public RsvpResponse getResponse() { return response; }
    public Instant getRespondedAt() { return respondedAt; }
}
