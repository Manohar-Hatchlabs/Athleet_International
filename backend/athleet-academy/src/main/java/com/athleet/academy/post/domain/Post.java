package com.athleet.academy.post.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "post")
public class Post extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    @Column(name = "author_user_id", nullable = false, updatable = false)
    private UUID authorUserId;

    @Column(name = "author_name", nullable = false)
    private String authorName;

    @Column(name = "posted_date", nullable = false)
    private LocalDate postedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "audience_scope", nullable = false)
    private AudienceScope audienceScope;

    @Column(name = "audience_target_id")
    private UUID audienceTargetId;

    @Column(name = "audience_label", nullable = false)
    private String audienceLabel;

    @Column(name = "media_file_id")
    private UUID mediaFileId;

    @Column(name = "media_url")
    private String mediaUrl;

    @Column(name = "rsvp_enabled", nullable = false)
    private boolean rsvpEnabled;

    protected Post() {
    }

    public Post(UUID organizationId, UUID authorUserId, String authorName, String title, String content,
                LocalDate postedDate, PostStatus status, AudienceScope audienceScope, UUID audienceTargetId,
                String audienceLabel, UUID mediaFileId, String mediaUrl, boolean rsvpEnabled) {
        this.organizationId = organizationId;
        this.authorUserId = authorUserId;
        this.authorName = authorName;
        this.title = title;
        this.content = content;
        this.postedDate = postedDate;
        this.status = status;
        this.audienceScope = audienceScope;
        this.audienceTargetId = audienceTargetId;
        this.audienceLabel = audienceLabel;
        this.mediaFileId = mediaFileId;
        this.mediaUrl = mediaUrl;
        this.rsvpEnabled = rsvpEnabled;
    }

    public void update(String title, String content, LocalDate postedDate, PostStatus status,
                       AudienceScope audienceScope, UUID audienceTargetId, String audienceLabel,
                       UUID mediaFileId, String mediaUrl, boolean rsvpEnabled) {
        this.title = title;
        this.content = content;
        this.postedDate = postedDate;
        this.status = status;
        this.audienceScope = audienceScope;
        this.audienceTargetId = audienceTargetId;
        this.audienceLabel = audienceLabel;
        this.mediaFileId = mediaFileId;
        this.mediaUrl = mediaUrl;
        this.rsvpEnabled = rsvpEnabled;
    }

    public UUID getOrganizationId() { return organizationId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public UUID getAuthorUserId() { return authorUserId; }
    public String getAuthorName() { return authorName; }
    public LocalDate getPostedDate() { return postedDate; }
    public PostStatus getStatus() { return status; }
    public AudienceScope getAudienceScope() { return audienceScope; }
    public UUID getAudienceTargetId() { return audienceTargetId; }
    public String getAudienceLabel() { return audienceLabel; }
    public UUID getMediaFileId() { return mediaFileId; }
    public String getMediaUrl() { return mediaUrl; }
    public boolean isRsvpEnabled() { return rsvpEnabled; }
}
