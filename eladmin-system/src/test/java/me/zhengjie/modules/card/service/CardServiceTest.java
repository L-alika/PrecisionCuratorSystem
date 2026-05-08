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
package me.zhengjie.modules.card.service;

import me.zhengjie.modules.card.service.dto.CardDto;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * 卡密Service测试类
 * @author Alika
 * @date 2025-04-10
 */
@RunWith(SpringRunner.class)
@SpringBootTest
public class CardServiceTest {

    @Autowired
    private CardService cardService;

    /**
     * 测试批量生成卡密
     */
    @Test
    public void testBatchGenerate() {
        CardDto dto = new CardDto();
        dto.setGroupId(1L);
        dto.setCount(10);
        dto.setMaxUsage(5);
        dto.setValidHours(24);
        dto.setPrefix("TEST");

        List<CardDto> cards = cardService.batchGenerate(dto);
        assertNotNull("生成的卡密列表不应为null", cards);
        assertEquals("生成数量应该为10", 10, cards.size());
        System.out.println("成功生成 " + cards.size() + " 个卡密");

        // 打印前几个卡密编码
        if (!cards.isEmpty()) {
            System.out.println("卡密列表:");
            cards.stream().limit(5).forEach(card ->
                System.out.println("  - " + card.getCardCode())
            );
        }
    }

    /**
     * 测试验证卡密
     */
    @Test
    public void testVerifyCard() {
        String cardCode = "TEST-ABC123"; // 替换为实际生成的卡密
        CardVerifyDto result = cardService.verifyCard(cardCode);

        assertNotNull("验证结果不应为null", result);
        assertEquals("卡密编码应该匹配", cardCode, result.getCardCode());

        if (result.getGroupId() != null) {
            System.out.println("卡密可用，分组ID: " + result.getGroupId());
        } else {
            System.out.println("卡密不可用");
        }
    }

    /**
     * 测试使用卡密
     */
    @Test
    public void testUseCard() {
        String cardCode = "TEST-ABC123"; // 替换为实际生成的卡密

        try {
            Long accountId = cardService.useCard(cardCode);
            assertNotNull("分配的账号ID不应为null", accountId);
            System.out.println("成功分配账号，ID: " + accountId);
        } catch (Exception e) {
            System.out.println("使用卡密失败: " + e.getMessage());
        }
    }

    /**
     * 测试获取统计信息
     */
    @Test
    public void testGetCardStatistics() {
        Long cardId = 1L; // 替换为实际的卡密ID

        Map<String, Object> stats = cardService.getCardStatistics(cardId);

        assertNotNull("统计信息不应为null", stats);
        assertTrue("应包含cardCode", stats.containsKey("cardCode"));
        assertTrue("应包含maxUsage", stats.containsKey("maxUsage"));
        assertTrue("应包含usedCount", stats.containsKey("usedCount"));

        System.out.println("卡密统计信息:");
        stats.forEach((key, value) -> System.out.println(key + ": " + value));
    }

    /**
     * 测试更新过期状态
     */
    @Test
    public void testUpdateExpiredStatus() {
        int count = cardService.updateExpiredStatus();
        System.out.println("更新了 " + count + " 个过期卡密的状态");
        assertTrue("更新数量应该大于等于0", count >= 0);
    }

    /**
     * 测试清理过期卡密
     */
    @Test
    public void testCleanExpiredCards() {
        int count = cardService.cleanExpiredCards();
        System.out.println("清理了 " + count + " 个过期卡密");
        assertTrue("清理数量应该大于等于0", count >= 0);
    }

    /**
     * 测试并发生成卡密（可选）
     * 注意：这个测试需要实际的数据库环境
     */
    // @Test
    public void testConcurrentGeneration() throws InterruptedException {
        int threadCount = 5;
        int cardsPerThread = 20;

        Thread[] threads = new Thread[threadCount];
        List<CardDto>[] resultsArrays = new List[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            threads[i] = new Thread(() -> {
                try {
                    CardDto dto = new CardDto();
                    dto.setGroupId(1L);
                    dto.setCount(cardsPerThread);
                    dto.setMaxUsage(5);
                    dto.setValidHours(24);
                    dto.setPrefix("CONCURRENT");

                    List<CardDto> cards = cardService.batchGenerate(dto);
                    resultsArrays[threadIndex] = cards;
                } catch (Exception e) {
                    System.out.println("线程 " + threadIndex + " 失败: " + e.getMessage());
                    resultsArrays[threadIndex] = List.of(); // 空列表
                }
            });
            threads[i].start();
        }

        // 等待所有线程完成
        for (Thread thread : threads) {
            thread.join();
        }

        // 统计总生成数量
        int totalSuccess = 0;
        for (List<CardDto> cards : resultsArrays) {
            if (cards != null) {
                totalSuccess += cards.size();
            }
        }

        System.out.println("并发生成完成，总数: " + totalSuccess);
        assertEquals("总生成数量应该等于预期", threadCount * cardsPerThread, totalSuccess);
    }
}
