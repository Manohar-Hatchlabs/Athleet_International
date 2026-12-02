package com.athleet.academy.post.web;

import com.athleet.academy.post.domain.PostStatus;
import com.athleet.academy.post.dto.PostDtos.PostDetailResponse;
import com.athleet.academy.post.dto.PostDtos.PostNotificationDispatched;
import com.athleet.academy.post.dto.PostDtos.PostRequest;
import com.athleet.academy.post.dto.PostDtos.PostSummaryResponse;
import com.athleet.academy.post.dto.PostDtos.RsvpRequest;
import com.athleet.academy.post.service.PostService;
import com.athleet.core.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}/posts")
@Tag(name = "Posts")
public class PostController {

    private final PostService posts;

    public PostController(PostService posts) {
        this.posts = posts;
    }

    @Operation(summary = "List posts for an organization")
    @GetMapping
    public PageResponse<PostSummaryResponse> list(@PathVariable UUID orgId,
                                                  @RequestParam(required = false) PostStatus status,
                                                  @RequestParam(required = false) @Size(max = 100) String search,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return posts.list(orgId, status, search, page, size);
    }

    @Operation(summary = "Get post details and RSVP attendees")
    @GetMapping("/{postId}")
    public PostDetailResponse get(@PathVariable UUID orgId, @PathVariable UUID postId) {
        return posts.get(orgId, postId);
    }

    @Operation(summary = "Create a post")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostSummaryResponse create(@PathVariable UUID orgId, @Valid @RequestBody PostRequest req) {
        return posts.create(orgId, req);
    }

    @Operation(summary = "Update a post")
    @PutMapping("/{postId}")
    public PostSummaryResponse update(@PathVariable UUID orgId, @PathVariable UUID postId,
                                      @Valid @RequestBody PostRequest req) {
        return posts.update(orgId, postId, req);
    }

    @Operation(summary = "Delete a post")
    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID orgId, @PathVariable UUID postId) {
        posts.delete(orgId, postId);
    }

    @Operation(summary = "Submit or update RSVP for a post")
    @PostMapping("/{postId}/rsvp")
    public PostDetailResponse rsvp(@PathVariable UUID orgId, @PathVariable UUID postId,
                                   @Valid @RequestBody RsvpRequest req) {
        return posts.rsvp(orgId, postId, req);
    }

    @Operation(summary = "Send email/SMS notification for a published post")
    @PostMapping("/{postId}/notify")
    public PostNotificationDispatched notifyAudience(@PathVariable UUID orgId, @PathVariable UUID postId) {
        return posts.notifyAudience(orgId, postId);
    }
}
