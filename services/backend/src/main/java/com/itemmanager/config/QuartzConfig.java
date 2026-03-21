package com.itemmanager.config;

import com.itemmanager.infrastructure.scheduler.DataCleanupJob;
import com.itemmanager.infrastructure.scheduler.ExpirationReminderJob;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBeanCustomizer;

import java.util.TimeZone;

/**
 * Quartz Scheduler 配置类
 *
 * 配置定时任务和触发器
 */
@Slf4j
@Configuration
public class QuartzConfig {

    /**
     * 过期提醒 Job 详情
     */
    @Bean
    public JobDetail expirationReminderJobDetail() {
        return JobBuilder.newJob(ExpirationReminderJob.class)
                .withIdentity("expirationReminderJob", "item-manager-jobs")
                .withDescription("检查即将过期物品并发送提醒")
                .storeDurably()
                .build();
    }

    /**
     * 过期提醒触发器
     * 执行时间：每天凌晨 2:00
     */
    @Bean
    public Trigger expirationReminderTrigger() {
        // Cron 表达式：秒 分 时 日 月 周
        // 0 0 2 * * ? = 每天凌晨 2:00 执行
        return TriggerBuilder.newTrigger()
                .forJob(expirationReminderJobDetail())
                .withIdentity("expirationReminderTrigger", "item-manager-triggers")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 2 * * ?")
                        .inTimeZone(TimeZone.getTimeZone("Asia/Shanghai")))
                .build();
    }

    /**
     * 数据清理 Job 详情
     */
    @Bean
    public JobDetail dataCleanupJobDetail() {
        return JobBuilder.newJob(DataCleanupJob.class)
                .withIdentity("dataCleanupJob", "item-manager-jobs")
                .withDescription("清理孤立数据和过期验证码")
                .storeDurably()
                .build();
    }

    /**
     * 数据清理触发器
     * 执行时间：每天凌晨 3:00
     */
    @Bean
    public Trigger dataCleanupTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(dataCleanupJobDetail())
                .withIdentity("dataCleanupTrigger", "item-manager-triggers")
                .withSchedule(CronScheduleBuilder.cronSchedule("1 0 3 * * ?")
                        .inTimeZone(TimeZone.getTimeZone("Asia/Shanghai")))
                .build();
    }

    /**
     * SchedulerFactoryBeanCustomizer
     * 自定义 Quartz Scheduler 配置
     */
    @Bean
    public SchedulerFactoryBeanCustomizer schedulerCustomizer() {
        return schedulerFactoryBean -> {
            // 设置 Scheduler 名称
            schedulerFactoryBean.setSchedulerName("ItemManagerScheduler");

            // 设置启动延迟（秒）
            schedulerFactoryBean.setStartupDelay(5);

            // 设置自动启动
            schedulerFactoryBean.setAutoStartup(true);

            // 设置覆盖已存在的作业
            schedulerFactoryBean.setOverwriteExistingJobs(true);

            log.info("Quartz Scheduler 配置完成");
        };
    }
}
