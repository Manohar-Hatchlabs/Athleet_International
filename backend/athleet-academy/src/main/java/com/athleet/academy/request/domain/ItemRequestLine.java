package com.athleet.academy.request.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "item_request_line")
public class ItemRequestLine extends BaseEntity {

    @Column(name = "item_request_id", nullable = false, updatable = false)
    private UUID itemRequestId;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @Column(name = "item_size", length = 40)
    private String itemSize;

    @Column(nullable = false)
    private int quantity;

    @Column(length = 300)
    private String description;

    public UUID getItemRequestId() { return itemRequestId; }
    public void setItemRequestId(UUID itemRequestId) { this.itemRequestId = itemRequestId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getItemSize() { return itemSize; }
    public void setItemSize(String itemSize) { this.itemSize = itemSize; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
