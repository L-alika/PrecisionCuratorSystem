/*
 *  Copyright 2019-2025 Alika
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.modules.card.tasks;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.modules.card.service.CardService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 卡密清理定时任务
 * @author Alika
 * @date 2025-04-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CardCleanupTask {

    private final CardService cardService;

    /**
     * 每天凌晨1点执行更新过期卡密状态
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void updateExpiredCardsStatus() {
        log.info("开始执行卡密过期状态更新任务...");
        try {
            int count = cardService.updateExpiredStatus();
            log.info("卡密过期状态更新完成，更新数量: {}", count);
        } catch (Exception e) {
            log.error("卡密过期状态更新失败", e);
        }
    }

    /**
     * 每天凌晨2点执行清理过期卡密
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredCards() {
        log.info("开始执行过期卡密清理任务...");
        try {
            int count = cardService.cleanExpiredCards();
            log.info("过期卡密清理完成，删除数量: {}", count);
        } catch (Exception e) {
            log.error("过期卡密清理失败", e);
        }
    }

    /**
     * 每小时执行一次更新过期状态（实时性要求高时启用）
     * 默认注释掉，需要时可以启用
     */
    // @Scheduled(cron = "0 0 * * * ?")
    public void updateExpiredStatusHourly() {
        log.info("开始执行卡密过期状态更新任务（每小时）...");
        try {
            int count = cardService.updateExpiredStatus();
            log.info("卡密过期状态更新完成，更新数量: {}", count);
        } catch (Exception e) {
            log.error("卡密过期状态更新失败", e);
        }
    }
}
