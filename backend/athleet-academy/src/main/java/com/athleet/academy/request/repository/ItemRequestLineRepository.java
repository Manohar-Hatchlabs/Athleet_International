package com.athleet.academy.request.repository;

import com.athleet.academy.request.domain.ItemRequestLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ItemRequestLineRepository extends JpaRepository<ItemRequestLine, UUID> {

    List<ItemRequestLine> findByItemRequestIdIn(Collection<UUID> itemRequestIds);
}
