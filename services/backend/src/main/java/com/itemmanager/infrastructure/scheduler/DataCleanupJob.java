package com.itemmanager.infrastructure.scheduler;

import com.itemmanager.infrastructure.persistence.ItemRepository;
import com.itemmanager.infrastructure.persistence.VerificationCodeRepository;
import com.itemmanager.infrastructure.storage.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * 数据清理定时任务
 *
 * 功能：
 * 1. 清理孤立图片文件
 * 2. 清理过期验证码
 *
 * 执行时间：每天凌晨 3:00 执行
 */
@Slf4j
@Component
public class DataCleanupJob implements Job {

    @Autowired
    private StorageService storageService;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("开始执行数据清理任务...");

        try {
            // 1. 清理孤立图片
            cleanupOrphanedImages();

            // 2. 清理过期验证码
            cleanupExpiredVerificationCodes();

            log.info("数据清理任务完成");

        } catch (Exception e) {
            log.error("数据清理任务执行失败", e);
            throw new JobExecutionException(e);
        }
    }

    /**
     * 清理孤立图片
     * 删除存在于存储中但数据库中无对应记录的图片
     */
    private void cleanupOrphanedImages() {
        log.info("开始清理孤立图片...");

        try {
            // 获取数据库中所有图片 URL
            List<String> dbImageUrls = itemRepository.findAllImageUrls();

            // 清理孤立图片
            int deletedCount = storageService.cleanupOrphanedFiles(dbImageUrls);

            log.info("孤立图片清理完成: 删除 {} 个文件", deletedCount);

        } catch (Exception e) {
            log.error("清理孤立图片失败", e);
        }
    }

    /**
     * 清理过期验证码
     * 删除创建时间超过 24 小时的验证码
     */
    private void cleanupExpiredVerificationCodes() {
        log.info("开始清理过期验证码...");

        try {
            Instant threshold = Instant.now().minusSeconds(24 * 60 * 60);
            int deletedCount = verificationCodeRepository.deleteByCreatedAtBefore(threshold);

            log.info("过期验证码清理完成: 删除 {} 条记录", deletedCount);

        } catch (Exception e) {
            log.error("清理过期验证码失败", e);
        }
    }
}
