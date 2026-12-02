package com.athleet.academy.post.repository;

import com.athleet.academy.post.domain.PostRsvp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostRsvpRepository extends JpaRepository<PostRsvp, UUID> {

    Optional<PostRsvp> findByPostIdAndUserId(UUID postId, UUID userId);

    List<PostRsvp> findByPostIdOrderByRespondedAtDesc(UUID postId);

    @Query("""
            select r.postId, r.response, count(r) from PostRsvp r
            where r.postId in :postIds
            group by r.postId, r.response
            """)
    List<Object[]> countByPostIds(Collection<UUID> postIds);

    List<PostRsvp> findByPostIdInAndUserId(Collection<UUID> postIds, UUID userId);
}
