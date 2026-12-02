package com.athleet.academy.request.repository;

import com.athleet.academy.request.domain.DeleteRequest;
import com.athleet.academy.request.domain.DeleteTargetType;
import com.athleet.academy.request.domain.RequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface DeleteRequestRepository extends JpaRepository<DeleteRequest, UUID>, JpaSpecificationExecutor<DeleteRequest> {

    Optional<DeleteRequest> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByOrganizationIdAndTargetTypeAndTargetIdAndStatus(
            UUID organizationId, DeleteTargetType targetType, UUID targetId, RequestStatus status);
}
