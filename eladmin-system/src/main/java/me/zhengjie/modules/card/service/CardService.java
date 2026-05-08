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
import me.zhengjie.modules.card.service.dto.CardQueryCriteria;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 卡密Service接口
 * @author Alika
 * @date 2024-04-08
 */
public interface CardService {

    /**
     * 查询卡密数据
     */
    Object queryAll(CardQueryCriteria criteria, Pageable pageable);

    /**
     * 查询所有卡密
     */
    List<CardDto> queryAll(CardQueryCriteria criteria);

    /**
     * 根据ID查询
     */
    CardDto findById(Long id);

    /**
     * 创建卡密
     */
    CardDto create(CardDto resources);

    /**
     * 更新卡密
     */
    CardDto update(CardDto resources);

    /**
     * 删除卡密
     */
    void delete(Set<Long> ids);

    /**
     * 导出卡密
     */
    void download(HttpServletResponse response, CardQueryCriteria criteria) throws IOException;

    /**
     * 批量生成卡密
     * @return 生成的卡密列表
     */
    List<CardDto> batchGenerate(CardDto resources);

    /**
     * 使用卡密（分配账号）
     * @param cardCode 卡密编码
     * @return 分配的账号ID，如果失败返回null
     */
    Long useCard(String cardCode);

    /**
     * 验证卡密是否可用
     * @param cardCode 卡密编码
     * @return 验证结果
     */
    CardVerifyDto verifyCard(String cardCode);

    /**
     * 清理过期卡密
     * @return 清理的卡密数量
     */
    int cleanExpiredCards();

    /**
     * 更新过期卡密状态
     * @return 更新的卡密数量
     */
    int updateExpiredStatus();

    /**
     * 获取卡密使用统计
     * @param cardId 卡密ID
     * @return 统计信息
     */
    Map<String, Object> getCardStatistics(Long cardId);

    /**
     * 根据查询条件批量删除卡密
     * @param criteria 查询条件
     * @return 删除的卡密数量
     */
    int deleteByCriteria(CardQueryCriteria criteria);

    /**
     * 批量删除所有过期的卡密（不限制30天）
     * @return 删除的卡密数量
     */
    int deleteAllExpired();
}
