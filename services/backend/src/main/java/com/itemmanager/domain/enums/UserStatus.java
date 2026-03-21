package com.itemmanager.domain.enums;

/**
 * 用户状态枚举
 */
public enum UserStatus {
    /**
     * 活跃状态
     */
    ACTIVE,

    /**
     * 非活跃状态
     */
    INACTIVE,

    /**
     * 待删除状态（30天保留期）
     */
    PENDING_DELETION,

    /**
     * 已删除状态
     */
    DELETED
}
