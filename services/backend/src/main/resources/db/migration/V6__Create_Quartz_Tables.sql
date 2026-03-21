-- V6__Create_Quartz_Tables.sql
-- 创建 Quartz Schema 和表结构

-- 创建 Quartz 专用的 Schema
CREATE SCHEMA IF NOT EXISTS quartz;

-- 在 quartz schema 中创建表

-- 1. Job Details 表
CREATE TABLE quartz.QRTZ_JOB_DETAILS (
    sched_name VARCHAR(120) NOT NULL,
    job_name VARCHAR(190) NOT NULL,
    job_group VARCHAR(190) NOT NULL,
    description VARCHAR(250) NULL,
    job_class_name VARCHAR(250) NOT NULL,
    is_durable BOOL NOT NULL,
    is_nonconcurrent BOOL NOT NULL,
    is_update_data BOOL NOT NULL,
    requests_recovery BOOL NOT NULL,
    job_data BYTEA NULL,
    PRIMARY KEY (sched_name, job_name, job_group)
);

-- 2. Triggers 表
CREATE TABLE quartz.QRTZ_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    job_name VARCHAR(190) NOT NULL,
    job_group VARCHAR(190) NOT NULL,
    description VARCHAR(250) NULL,
    next_fire_time BIGINT NULL,
    prev_fire_time BIGINT NULL,
    priority INTEGER NULL,
    trigger_state VARCHAR(16) NOT NULL,
    trigger_type VARCHAR(8) NOT NULL,
    start_time BIGINT NOT NULL,
    end_time BIGINT NULL,
    calendar_name VARCHAR(190) NULL,
    misfire_instr SMALLINT NULL,
    job_data BYTEA NULL,
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, job_name, job_group)
        REFERENCES quartz.QRTZ_JOB_DETAILS(sched_name, job_name, job_group)
);

-- 3. Simple Triggers 表
CREATE TABLE quartz.QRTZ_SIMPLE_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    repeat_count BIGINT NOT NULL,
    repeat_interval BIGINT NOT NULL,
    times_triggered BIGINT NOT NULL,
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, trigger_name, trigger_group)
        REFERENCES quartz.QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);

-- 4. Cron Triggers 表
CREATE TABLE quartz.QRTZ_CRON_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    cron_expression VARCHAR(120) NOT NULL,
    time_zone_id VARCHAR(80),
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, trigger_name, trigger_group)
        REFERENCES quartz.QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);

-- 5. Simprop Triggers 表
CREATE TABLE quartz.QRTZ_SIMPROP_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    str_prop_1 VARCHAR(512) NULL,
    str_prop_2 VARCHAR(512) NULL,
    str_prop_3 VARCHAR(512) NULL,
    int_prop_1 INT NULL,
    int_prop_2 INT NULL,
    long_prop_1 BIGINT NULL,
    long_prop_2 BIGINT NULL,
    dec_prop_1 NUMERIC(13,4) NULL,
    dec_prop_2 NUMERIC(13,4) NULL,
    bool_prop_1 BOOL NULL,
    bool_prop_2 BOOL NULL,
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, trigger_name, trigger_group)
        REFERENCES quartz.QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);

-- 6. Blob Triggers 表
CREATE TABLE quartz.QRTZ_BLOB_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    blob_data BYTEA NULL,
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, trigger_name, trigger_group)
        REFERENCES quartz.QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);

-- 7. Calendars 表
CREATE TABLE quartz.QRTZ_CALENDARS (
    sched_name VARCHAR(120) NOT NULL,
    calendar_name VARCHAR(190) NOT NULL,
    calendar BYTEA NOT NULL,
    PRIMARY KEY (sched_name, calendar_name)
);

-- 8. Paused Trigger Groups 表
CREATE TABLE quartz.QRTZ_PAUSED_TRIGGER_GRPS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    PRIMARY KEY (sched_name, trigger_group)
);

-- 9. Fired Triggers 表
CREATE TABLE quartz.QRTZ_FIRED_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    entry_id VARCHAR(95) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    instance_name VARCHAR(190) NOT NULL,
    fired_time BIGINT NOT NULL,
    sched_time BIGINT NOT NULL,
    priority INTEGER NOT NULL,
    state VARCHAR(16) NOT NULL,
    job_name VARCHAR(190) NULL,
    job_group VARCHAR(190) NULL,
    is_nonconcurrent BOOL NULL,
    requests_recovery BOOL NULL,
    PRIMARY KEY (sched_name, entry_id)
);

-- 10. Scheduler State 表
CREATE TABLE quartz.QRTZ_SCHEDULER_STATE (
    sched_name VARCHAR(120) NOT NULL,
    instance_name VARCHAR(190) NOT NULL,
    last_checkin_time BIGINT NOT NULL,
    checkin_interval BIGINT NOT NULL,
    PRIMARY KEY (sched_name, instance_name)
);

-- 11. Locks 表
CREATE TABLE quartz.QRTZ_LOCKS (
    sched_name VARCHAR(120) NOT NULL,
    lock_name VARCHAR(40) NOT NULL,
    PRIMARY KEY (sched_name, lock_name)
);

-- 12. Simple Properties Triggers 表
CREATE TABLE quartz.QRTZ_SIMPLE_PROP_TRIGGERS (
    sched_name VARCHAR(120) NOT NULL,
    trigger_name VARCHAR(190) NOT NULL,
    trigger_group VARCHAR(190) NOT NULL,
    str_prop_1 VARCHAR(512) NULL,
    str_prop_2 VARCHAR(512) NULL,
    str_prop_3 VARCHAR(512) NULL,
    int_prop_1 INT NULL,
    int_prop_2 INT NULL,
    long_prop_1 BIGINT NULL,
    long_prop_2 BIGINT NULL,
    dec_prop_1 NUMERIC(13,4) NULL,
    dec_prop_2 NUMERIC(13,4) NULL,
    bool_prop_1 BOOL NULL,
    bool_prop_2 BOOL NULL,
    PRIMARY KEY (sched_name, trigger_name, trigger_group),
    FOREIGN KEY (sched_name, trigger_name, trigger_group)
        REFERENCES quartz.QRTZ_TRIGGERS(sched_name, trigger_name, trigger_group)
);

-- 创建索引以提高性能
CREATE INDEX idx_quartz_t_j ON quartz.QRTZ_TRIGGERS(sched_name, job_name, job_group);
CREATE INDEX idx_quartz_t_jg ON quartz.QRTZ_TRIGGERS(sched_name, job_group);
CREATE INDEX idx_quartz_t_c ON quartz.QRTZ_TRIGGERS(sched_name, calendar_name);
CREATE INDEX idx_quartz_t_g ON quartz.QRTZ_TRIGGERS(sched_name, trigger_group);
CREATE INDEX idx_quartz_t_state ON quartz.QRTZ_TRIGGERS(sched_name, trigger_state);
CREATE INDEX idx_quartz_t_nft ON quartz.QRTZ_TRIGGERS(sched_name, next_fire_time);
CREATE INDEX idx_quartz_t_nft_st ON quartz.QRTZ_TRIGGERS(sched_name, trigger_state, next_fire_time);
CREATE INDEX idx_quartz_t_nft_misfire ON quartz.QRTZ_TRIGGERS(sched_name, misfire_instr, next_fire_time);
CREATE INDEX idx_quartz_ft_tg ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, trigger_group);
CREATE INDEX idx_quartz_ft_trig_name ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, trigger_name);
CREATE INDEX idx_quartz_ft_tg_name ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, trigger_group, trigger_name);
CREATE INDEX idx_quartz_ft_inst_job_req_rcvry ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, instance_name, requests_recovery);
CREATE INDEX idx_quartz_ft_j_g ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, job_name, job_group);
CREATE INDEX idx_quartz_ft_jg ON quartz.QRTZ_FIRED_TRIGGERS(sched_name, job_group);

-- 授权（如果需要）
-- GRANT ALL PRIVILEGES ON SCHEMA quartz TO item_manager;
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA quartz TO item_manager;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA quartz TO item_manager;

COMMENT ON SCHEMA quartz IS 'Quartz Scheduler 表结构';
COMMENT ON TABLE quartz.QRTZ_JOB_DETAILS IS 'Quartz 任务详情表';
COMMENT ON TABLE quartz.QRTZ_TRIGGERS IS 'Quartz 触发器表';
COMMENT ON TABLE quartz.QRTZ_CRON_TRIGGERS IS 'Quartz Cron 触发器表';
COMMENT ON TABLE quartz.QRTZ_SIMPLE_TRIGGERS IS 'Quartz 简单触发器表';
COMMENT ON TABLE quartz.QRTZ_SCHEDULER_STATE IS 'Quartz 调度器状态表';
COMMENT ON TABLE quartz.QRTZ_LOCKS IS 'Quartz 锁表';
