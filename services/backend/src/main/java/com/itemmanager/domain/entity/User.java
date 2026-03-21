package com.itemmanager.domain.entity;

import com.itemmanager.domain.enums.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * 用户实体
 */
@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 手机号码（唯一）
     */
    @NotNull(message = "手机号码不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号码格式不正确")
    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    /**
     * 用户昵称
     */
    @Column(name = "nickname", length = 50)
    private String nickname;

    /**
     * 头像URL
     */
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    /**
     * 默认提前提醒天数（1-30天）
     */
    @NotNull(message = "提前提醒天数不能为空")
    @Min(value = 1, message = "提前提醒天数最小为1天")
    @Max(value = 30, message = "提前提醒天数最大为30天")
    @Column(name = "reminder_advance_days", nullable = false)
    private Integer reminderAdvanceDays = 7;

    /**
     * 用户状态
     */
    @NotNull(message = "用户状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    /**
     * 计划删除时间（30天保留期后）
     */
    @Column(name = "scheduled_deletion_at")
    private Instant scheduledDeletionAt;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * 请求账户删除
     */
    public void requestDeletion() {
        this.status = UserStatus.PENDING_DELETION;
        this.scheduledDeletionAt = Instant.now().plus(30, ChronoUnit.DAYS);
    }

    /**
     * 恢复账户
     */
    public void restore() {
        this.status = UserStatus.ACTIVE;
        this.scheduledDeletionAt = null;
    }

    /**
     * 检查是否可以永久删除
     */
    public boolean canBePermanentlyDeleted() {
        return this.status == UserStatus.PENDING_DELETION
            && this.scheduledDeletionAt != null
            && Instant.now().isAfter(this.scheduledDeletionAt);
    }
}
