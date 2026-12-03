package com.athleet.academy.post.dto;

import com.athleet.academy.post.domain.AudienceScope;
import com.athleet.academy.post.domain.PostStatus;
import com.athleet.academy.post.domain.RsvpResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class PostDtos {

    private PostDtos() {
    }

    public record PostRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 10000) String content,
            @NotNull LocalDate postedDate,
            @NotNull PostStatus status,
            @NotNull AudienceScope audienceScope,
            UUID audienceTargetId,
            UUID mediaFileId,
            @Size(max = 500) String mediaUrl,
            boolean rsvpEnabled,
            boolean sendNotification) {
    }

    public record RsvpRequest(@NotNull RsvpResponse response) {
    }

    public record RsvpAttendeeResponse(UUID userId, String userName, RsvpResponse response, Instant respondedAt) {
    }

    public record RsvpCounts(long going, long maybe, long notGoing) {
    }

    public record PostSummaryResponse(
            UUID id,
            String title,
            String content,
            String authorName,
            LocalDate postedDate,
            PostStatus status,
            AudienceScope audienceScope,
            UUID audienceTargetId,
            String audienceLabel,
            UUID mediaFileId,
            String mediaDownloadUrl,
            String mediaUrl,
            boolean rsvpEnabled,
            RsvpCounts rsvpCounts,
            RsvpResponse myRsvp,
            boolean canManage,
            Instant createdAt) {
    }

    public record PostDetailResponse(
            PostSummaryResponse post,
            List<RsvpAttendeeResponse> attendees) {
    }

    public record PostNotificationDispatched(int recipientCount, String channelSummary) {
    }
}
