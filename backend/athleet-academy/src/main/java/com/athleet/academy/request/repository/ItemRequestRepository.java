package com.athleet.academy.request.repository;

import com.athleet.academy.request.domain.ItemRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ItemRequestRepository extends JpaRepository<ItemRequest, UUID>, JpaSpecificationExecutor<ItemRequest> {

    Optional<ItemRequest> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
