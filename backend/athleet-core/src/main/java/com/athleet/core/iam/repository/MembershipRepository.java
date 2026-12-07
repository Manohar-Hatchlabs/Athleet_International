package com.athleet.core.iam.repository;

import com.athleet.core.iam.domain.Membership;
import com.athleet.core.iam.domain.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {

    List<Membership> findByUserIdAndStatus(UUID userId, MembershipStatus status);

    Optional<Membership> findByUserIdAndOrganizationIdAndStatus(UUID userId, UUID organizationId, MembershipStatus status);

    Optional<Membership> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    Optional<Membership> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByRoleId(UUID roleId);

    long countByOrganizationIdAndStatus(UUID organizationId, MembershipStatus status);

    @Query("select count(m) > 0 from Membership m where m.centerId = :centerId and m.status = :status")
    boolean anyForCenter(UUID centerId, MembershipStatus status);

    @Query("select m.userId from Membership m where m.organizationId = :orgId and m.status = :status and m.userId in :userIds")
    List<UUID> userIdsInOrganization(UUID orgId, MembershipStatus status, java.util.Collection<UUID> userIds);

    /** Of these users, those who may work at the center: head-office staff (no center) or staff assigned to that center. */
    @Query("""
            select m.userId from Membership m where m.organizationId = :orgId and m.status = :status and m.userId in :userIds
              and (m.centerId is null or m.centerId = :centerId)
            """)
    List<UUID> userIdsForCenter(UUID orgId, UUID centerId, MembershipStatus status, java.util.Collection<UUID> userIds);

    /** Of these users, those assigned to this center (head-office staff excluded). */
    @Query("""
            select m.userId from Membership m where m.organizationId = :orgId and m.status = :status and m.userId in :userIds
              and m.centerId = :centerId
            """)
    List<UUID> userIdsAssignedToCenter(UUID orgId, UUID centerId, MembershipStatus status, java.util.Collection<UUID> userIds);

    /** Users with a staff (non-student) membership in the organization. */
    @Query("""
            select m.userId from Membership m, Role r where r.id = m.roleId and m.organizationId = :orgId
              and m.status = :status and r.roleType <> com.athleet.core.iam.domain.RoleType.STUDENT
            """)
    List<UUID> staffUserIds(UUID orgId, MembershipStatus status);

    /** Users with a staff (non-student) membership assigned to this center (head-office staff excluded). */
    @Query("""
            select m.userId from Membership m, Role r where r.id = m.roleId and m.organizationId = :orgId
              and m.status = :status and m.centerId = :centerId and r.roleType <> com.athleet.core.iam.domain.RoleType.STUDENT
            """)
    List<UUID> staffUserIdsAssignedToCenter(UUID orgId, UUID centerId, MembershipStatus status);
}
