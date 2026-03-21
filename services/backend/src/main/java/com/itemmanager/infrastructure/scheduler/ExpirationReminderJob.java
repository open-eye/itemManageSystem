package com.itemmanager.infrastructure.scheduler;

import com.itemmanager.domain.entity.Item;
import com.itemmanager.domain.enums.ItemStatus;
import com.itemmanager.infrastructure.persistence.ItemRepository;
import com.itemmanager.infrastructure.rabbitmq.ReminderProducer;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 过期提醒定时任务
 *
 * 功能：每天检查即将过期的物品，并发送提醒通知
 * 执行时间：每天凌晨 2:00 执行
 */
@Slf4j
@Component
public class ExpirationReminderJob implements Job {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ReminderProducer reminderProducer;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("开始执行过期提醒任务...");

        try {
            // 获取任务参数
            JobDataMap dataMap = context.getJobDetail().getJobDataMap();
            int advanceDays = dataMap.getInt("advanceDays");
            if (advanceDays == 0) {
                advanceDays = 7; // 默认提前 7 天
            }

            // 计算提醒日期范围
            LocalDate today = LocalDate.now();
            LocalDate reminderEndDate = today.plusDays(advanceDays);

            log.info("检查过期日期范围: {} 至 {}", today, reminderEndDate);

            // 查询即将过期的物品
            List<Item> expiringItems = itemRepository
                .findByExpirationDateBetweenAndReminderEnabledTrueAndStatus(
                    today,
                    reminderEndDate,
                    ItemStatus.NORMAL
                );

            log.info("找到 {} 个即将过期的物品", expiringItems.size());

            // 为每个物品发送提醒
            int successCount = 0;
            int failCount = 0;

            for (Item item : expiringItems) {
                try {
                    // 发送提醒
                    reminderProducer.sendExpirationReminder(item);
                    successCount++;

                    log.debug("已发送提醒: 物品ID={}, 名称={}", item.getId(), item.getName());
                } catch (Exception e) {
                    failCount++;
                    log.error("发送提醒失败: 物品ID={}, 错误: {}", item.getId(), e.getMessage(), e);
                }
            }

            log.info("过期提醒任务完成: 成功={}, 失败={}", successCount, failCount);

        } catch (Exception e) {
            log.error("过期提醒任务执行失败", e);
            throw new JobExecutionException(e);
        }
    }
}
