package com.itemmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 物品管理系统主应用
 */
@SpringBootApplication
@EnableScheduling
public class ItemManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItemManagerApplication.class, args);
    }
}
