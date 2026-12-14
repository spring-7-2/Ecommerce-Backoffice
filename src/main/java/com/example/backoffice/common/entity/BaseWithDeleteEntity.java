package com.example.backoffice.common.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@Getter
@MappedSuperclass
public class BaseWithDeleteEntity extends BaseEntity {
    @Column(name = "is_deleted", nullable = false)    
    private boolean isDeleted = false;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void delete() {
        if (this.isDeleted) {
            return;
        }
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.isDeleted = false;
        this.deletedAt = null;
    }    
}
