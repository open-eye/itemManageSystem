package com.itemmanager.domain.entity;

import com.itemmanager.domain.enums.ReminderStatus;
import com.itemmanager.domain.enums.ReminderType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

/**
 * 提醒记录实体
 */
@Data
@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属用户
     */
    @NotNull(message = "用户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 关联物品
     */
    @NotNull(message = "物品不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    /**
     * 提醒类型
     */
    @NotNull(message = "提醒类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "reminder_type", nullable = false, length = 20)
    private ReminderType reminderType;

    /**
     * 提醒日期
     */
    @NotNull(message = "提醒日期不能为空")
    @Column(name = "reminder_date", nullable = false)
    private LocalDate reminderDate;

    /**
     * 提醒状态
     */
    @NotNull(message = "提醒状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReminderStatus status = ReminderStatus.PENDING;

    /**
     * 实际发送时间
     */
    @Column(name = "sent_at")
    private Instant sentAt;

    /**
     * 失败时间
     */
    @Column(name = "failed_at")
    private Instant failedAt;

    /**
     * 失败原因
     */
    @Size(max = 500, message = "失败原因不能超过500个字符")
    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    /**
     * 重试次数
     */
    @Min(value = 0, message = "重试次数不能为负数")
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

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
     * 标记为已发送
     */
    public void markAsSent() {
        this.status = ReminderStatus.SENT;
        this.sentAt = Instant.now();
    }

    /**
     * 标记为失败
     */
    public void markAsFailed(String reason) {
        this.status = ReminderStatus.FAILED;
        this.failedAt = Instant.now();
        this.failureReason = reason;
        this.retryCount++;
    }

    /**
     * 检查是否可以重试（最多重试3次）
     */
    public boolean canRetry() {
        return this.status == ReminderStatus.FAILED && this.retryCount < 3;
    }
}
