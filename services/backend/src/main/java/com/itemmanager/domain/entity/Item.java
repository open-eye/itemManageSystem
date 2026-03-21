package com.itemmanager.domain.entity;

import com.itemmanager.domain.enums.ItemStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;
import java.time.LocalDate;

/**
 * 物品实体（核心实体）
 * 包含所有验证规则、边界值约束和业务逻辑
 */
@Data
@Entity
@Table(name = "items")
public class Item {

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
     * 所属分类（可空，分类删除时设为NULL）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * 物品名称（必填，最大100字符，支持UTF-8和Emoji）
     */
    @NotBlank(message = "物品名称不能为空")
    @Size(max = 100, message = "物品名称不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 数量（必填，1-999999）
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Max(value = 999999, message = "数量不能超过999999")
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    /**
     * 购买日期（必填，不能是未来日期）
     */
    @NotNull(message = "购买日期不能为空")
    @PastOrPresent(message = "购买日期不能是未来日期")
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    /**
     * 过期日期（选填，必须>=购买日期）
     */
    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    /**
     * 图片URL（选填）
     */
    @URL(message = "图片URL格式不正确")
    @Size(max = 500, message = "图片URL不能超过500个字符")
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * 备注（选填，最大500字符）
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    @Column(name = "notes", length = 500)
    private String notes;

    /**
     * 提醒开关（默认开启）
     */
    @NotNull(message = "提醒开关不能为空")
    @Column(name = "reminder_enabled", nullable = false)
    private Boolean reminderEnabled = true;

    /**
     * 物品状态
     */
    @NotNull(message = "物品状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ItemStatus status = ItemStatus.NORMAL;

    /**
     * 版本号（乐观锁）
     */
    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;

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
     * 去除名称和备注前后空白字符
     */
    @PrePersist
    @PreUpdate
    public void trimFields() {
        if (this.name != null) {
            this.name = this.name.trim();
        }
        if (this.notes != null) {
            this.notes = this.notes.trim();
        }
    }

    /**
     * 验证跨字段规则：过期日期必须>=购买日期
     */
    @AssertTrue(message = "过期日期不能早于购买日期")
    @Transient
    public boolean isExpirationDateValid() {
        if (expirationDate == null) {
            return true;  // 选填字段，允许为空
        }
        return !expirationDate.isBefore(purchaseDate);
    }

    /**
     * 更新物品状态（根据过期日期和当前日期）
     */
    public void updateStatus(int reminderAdvanceDays) {
        if (expirationDate == null) {
            this.status = ItemStatus.NORMAL;
            return;
        }

        LocalDate today = LocalDate.now();
        if (today.isAfter(expirationDate)) {
            this.status = ItemStatus.EXPIRED;
        } else if (today.plusDays(reminderAdvanceDays).isAfter(expirationDate) || today.isEqual(expirationDate)) {
            this.status = ItemStatus.EXPIRING_SOON;
        } else {
            this.status = ItemStatus.NORMAL;
        }
    }

    /**
     * 检查是否需要发送提醒
     */
    public boolean needsReminder(int reminderAdvanceDays) {
        if (!reminderEnabled || expirationDate == null) {
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDate reminderDate = expirationDate.minusDays(reminderAdvanceDays);

        // 今天是提醒日期或已经过期
        return !today.isBefore(reminderDate);
    }
}
