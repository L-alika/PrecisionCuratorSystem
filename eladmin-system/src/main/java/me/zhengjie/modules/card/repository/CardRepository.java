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
package me.zhengjie.modules.card.repository;

import me.zhengjie.modules.card.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 卡密Repository
 * @author Alika
 * @date 2024-04-08
 */
public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    /**
     * 根据卡密编码查询
     */
    Optional<Card> findByCardCode(String cardCode);

    /**
     * 统计指定分组下的卡密数量
     * @param groupId 分组ID
     * @return 卡密数量
     */
    long countByGroupId(Long groupId);

    /**
     * 统计指定分组下已使用的卡密数量
     * @param groupId 分组ID
     * @param usedCount 最小使用次数
     * @return 已使用卡密数量
     */
    long countByGroupIdAndUsedCountGreaterThan(Long groupId, Integer usedCount);

    /**
     * 查询所有卡密编码
     * @return 卡密编码集合
     */
    @Query("SELECT c.cardCode FROM Card c")
    Set<String> findAllCardCodes();

    /**
     * 查询指定分组下可用的卡密（状态正常且未过期）
     * @param groupId 分组ID
     * @return 可用卡密列表
     */
    @Query("SELECT c FROM Card c WHERE c.groupId = :groupId AND c.status = '正常' " +
           "AND c.enabled = true AND (c.expireTime IS NULL OR c.expireTime > CURRENT_TIMESTAMP)")
    List<Card> findAvailableCardsByGroupId(@Param("groupId") Long groupId);
}
