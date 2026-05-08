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
package me.zhengjie.modules.card.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.exception.EntityNotFoundException;
import me.zhengjie.modules.account.domain.Account;
import me.zhengjie.modules.account.repository.AccountRepository;
import me.zhengjie.modules.card.domain.Card;
import me.zhengjie.modules.card.exception.CardDisabledException;
import me.zhengjie.modules.card.exception.CardExpiredException;
import me.zhengjie.modules.card.exception.CardUsageLimitException;
import me.zhengjie.modules.card.repository.CardRepository;
import me.zhengjie.modules.card.service.CardService;
import me.zhengjie.modules.card.service.dto.CardDto;
import me.zhengjie.modules.card.service.dto.CardQueryCriteria;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import me.zhengjie.modules.group.service.GroupService;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * 卡密Service实现
 * @author Alika
 * @date 2024-04-08
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final GroupService groupService;
    private final AccountRepository accountRepository;
    private final me.zhengjie.modules.group.repository.GroupRepository groupRepository;

    /**
     * 判断当前用户是否为私有用户
     * 私有用户只能看到自己创建的数据
     */
    private boolean isPrivateUser() {
        try {
            String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();

            // 主要通过用户名模式判断，简单可靠
            if (currentUsername != null) {
                String username = currentUsername.toLowerCase();
                if (username.startsWith("private_") ||
                    username.startsWith("user_") ||
                    username.startsWith("limited_")) {
                    return true;
                }
            }

        } catch (Exception e) {
            // 如果获取用户信息失败，默认为非私有用户
            System.err.println("判断私有用户失败: " + e.getMessage());
        }
        return false;
    }

    // 本地锁，用于防止卡密生成时的并发问题
    private final Lock cardGenerationLock = new ReentrantLock();

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Object queryAll(CardQueryCriteria criteria, Pageable pageable) {
        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        Page<Card> page = cardRepository.findAll(
            (root, query, cb) -> {
                // 先构建基础查询条件
                javax.persistence.criteria.Predicate basicPredicate = buildQueryPredicate(root, criteria, cb);

                // 如果是私有用户，只查询自己创建的数据
                if (isPrivateUser) {
                    String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();
                    javax.persistence.criteria.Predicate privateUserPredicate = cb.equal(root.get("createBy"), currentUsername);
                    return cb.and(basicPredicate, privateUserPredicate);
                }

                // 管理员和其他用户：排除私有用户创建的数据
                // 私有用户的数据对其他用户是不可见的
                javax.persistence.criteria.Predicate notPrivateUserPredicate = cb.notLike(
                    root.get("createBy"),
                    "private_%"
                );
                notPrivateUserPredicate = cb.and(
                    notPrivateUserPredicate,
                    cb.notLike(root.get("createBy"), "user_%")
                );
                notPrivateUserPredicate = cb.and(
                    notPrivateUserPredicate,
                    cb.notLike(root.get("createBy"), "limited_%")
                );

                return cb.and(basicPredicate, notPrivateUserPredicate);
            }, pageable);
        return PageUtil.toPage(page.map(this::toDto));
    }

    @Override
    public List<CardDto> queryAll(CardQueryCriteria criteria) {
        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        return cardRepository.findAll(
            (root, query, cb) -> {
                // 先构建基础查询条件
                javax.persistence.criteria.Predicate basicPredicate = buildQueryPredicate(root, criteria, cb);

                // 如果是私有用户，只查询自己创建的数据
                if (isPrivateUser) {
                    String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();
                    javax.persistence.criteria.Predicate privateUserPredicate = cb.equal(root.get("createBy"), currentUsername);
                    return cb.and(basicPredicate, privateUserPredicate);
                }

                // 管理员和其他用户：排除私有用户创建的数据
                // 私有用户的数据对其他用户是不可见的
                javax.persistence.criteria.Predicate notPrivateUserPredicate = cb.notLike(
                    root.get("createBy"),
                    "private_%"
                );
                notPrivateUserPredicate = cb.and(
                    notPrivateUserPredicate,
                    cb.notLike(root.get("createBy"), "user_%")
                );
                notPrivateUserPredicate = cb.and(
                    notPrivateUserPredicate,
                    cb.notLike(root.get("createBy"), "limited_%")
                );

                return cb.and(basicPredicate, notPrivateUserPredicate);
            })
            .stream().map(this::toDto).collect(Collectors.toList());
    }

    /**
     * 构建查询条件
     */
    private javax.persistence.criteria.Predicate buildQueryPredicate(
            javax.persistence.criteria.Root<Card> root,
            CardQueryCriteria criteria,
            javax.persistence.criteria.CriteriaBuilder cb) {

        javax.persistence.criteria.Predicate predicate = QueryHelp.getPredicate(root, criteria, cb);

        // 使用 QueryHelp 处理基础条件后，添加自定义条件
        List<javax.persistence.criteria.Predicate> predicates = new ArrayList<>();
        if (predicate != null) {
            predicates.add(predicate);
        }

        // 分组ID查询
        if (criteria.getGroupId() != null) {
            predicates.add(cb.equal(root.get("groupId"), criteria.getGroupId()));
        }

        // 状态查询
        if (criteria.getStatus() != null && !criteria.getStatus().trim().isEmpty()) {
            predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
        }

        // 分配状态查询
        if (criteria.getAssignedAccountId() != null && !criteria.getAssignedAccountId().trim().isEmpty()) {
            if ("null".equals(criteria.getAssignedAccountId())) {
                // 未分配
                predicates.add(cb.isNull(root.get("assignedAccountId")));
            } else if ("notNull".equals(criteria.getAssignedAccountId())) {
                // 已分配
                predicates.add(cb.isNotNull(root.get("assignedAccountId")));
            }
        }

        // 到期时间范围查询
        if (criteria.getExpireTimeStart() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("expireTime"), criteria.getExpireTimeStart()));
        }
        if (criteria.getExpireTimeEnd() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("expireTime"), criteria.getExpireTimeEnd()));
        }

        // 启用状态查询
        if (criteria.getEnabled() != null) {
            predicates.add(cb.equal(root.get("enabled"), criteria.getEnabled()));
        }

        // 使用情况查询
        if (criteria.getUsageStatus() != null) {
            switch (criteria.getUsageStatus()) {
                case "已用完":
                    predicates.add(cb.equal(root.get("status"), "已用完"));
                    break;
                case "未使用":
                    predicates.add(cb.equal(root.get("usedCount"), 0));
                    break;
                case "部分使用":
                    predicates.add(cb.greaterThan(root.get("usedCount"), 0));
                    predicates.add(cb.lessThan(root.get("usedCount"), root.get("maxUsage")));
                    break;
                case "使用中":
                    predicates.add(cb.greaterThan(root.get("usedCount"), 0));
                    predicates.add(cb.lessThan(root.get("usedCount"), root.get("maxUsage")));
                    predicates.add(cb.equal(root.get("status"), "正常"));
                    break;
            }
        }

        // 创建时间范围查询
        if (criteria.getCreateTimeStart() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createTime"), criteria.getCreateTimeStart()));
        }
        if (criteria.getCreateTimeEnd() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createTime"), criteria.getCreateTimeEnd()));
        }

        // 已使用次数范围查询
        if (criteria.getUsedCountMin() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("usedCount"), criteria.getUsedCountMin()));
        }
        if (criteria.getUsedCountMax() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("usedCount"), criteria.getUsedCountMax()));
        }

        return predicates.isEmpty() ? cb.conjunction()
            : cb.and(predicates.toArray(new javax.persistence.criteria.Predicate[0]));
    }

    @Override
    public CardDto findById(Long id) {
        Card card = cardRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(Card.class, "卡密", String.valueOf(id)));

        // 如果是私有用户，只能访问自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(card.getCreateBy())) {
                throw new EntityNotFoundException(Card.class, "卡密", String.valueOf(id));
            }
        }

        return toDto(card);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CardDto create(CardDto resources) {
        // 参数校验
        validateCardDto(resources);

        // 检查卡密编码是否已存在
        if (cardRepository.findByCardCode(resources.getCardCode()).isPresent()) {
            throw new EntityExistException(Card.class, "cardCode", resources.getCardCode());
        }

        // 获取分组名称
        if (resources.getGroupId() != null) {
            String groupName = groupService.findById(resources.getGroupId()).getGroupName();
            resources.setGroupName(groupName);
        }

        Card card = toEntity(resources);
        normalizeCardValidity(card);
        Card savedCard = cardRepository.save(card);

        // 更新分组的卡密数量
        updateGroupCardCount(resources.getGroupId());

        return toDto(savedCard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CardDto update(CardDto resources) {
        // 参数校验
        if (resources.getId() == null) {
            throw new IllegalArgumentException("卡密ID不能为空");
        }

        Card card = cardRepository.findById(resources.getId())
            .orElseThrow(() -> new EntityNotFoundException(Card.class, "卡密", String.valueOf(resources.getId())));

        // 如果是私有用户，只能修改自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(card.getCreateBy())) {
                throw new EntityNotFoundException(Card.class, "卡密", String.valueOf(resources.getId()));
            }
        }

        // 检查卡密编码是否被其他卡密使用
        if (resources.getCardCode() != null && !card.getCardCode().equals(resources.getCardCode())) {
            if (cardRepository.findByCardCode(resources.getCardCode()).isPresent()) {
                throw new EntityExistException(Card.class, "cardCode", resources.getCardCode());
            }
        }

        // 获取分组名称
        if (resources.getGroupId() != null) {
            String groupName = groupService.findById(resources.getGroupId()).getGroupName();
            resources.setGroupName(groupName);
        }

        Long oldGroupId = card.getGroupId();
        mergeCard(card, resources);
        normalizeCardValidity(card);
        Card savedCard = cardRepository.save(card);

        // 如果分组发生了变化，需要更新两个分组的卡密数量
        if (!Objects.equals(oldGroupId, resources.getGroupId())) {
            updateGroupCardCount(oldGroupId); // 更新原分组
            updateGroupCardCount(resources.getGroupId()); // 更新新分组
        }

        return toDto(savedCard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("删除的ID列表不能为空");
        }

        // 如果是私有用户，只能删除自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = me.zhengjie.utils.SecurityUtils.getCurrentUsername();
            Set<Long> groupIds = new java.util.HashSet<>();

            for (Long id : ids) {
                Card card = cardRepository.findById(id).orElse(null);
                if (card == null) {
                    throw new EntityNotFoundException(Card.class, "卡密", String.valueOf(id));
                }

                if (!currentUsername.equals(card.getCreateBy())) {
                    throw new EntityNotFoundException(Card.class, "卡密", String.valueOf(id));
                }

                if (card.getGroupId() != null) {
                    groupIds.add(card.getGroupId());
                }
            }

            // 删除卡密前释放已占用账号
            releaseAssignedAccounts(new ArrayList<>(cardsByIds(ids)));
            cardRepository.deleteAllById(ids);
            log.info("删除卡密，ID: {}", ids);

            // 更新所有受影响分组的卡密数量
            for (Long groupId : groupIds) {
                updateGroupCardCount(groupId);
            }
        } else {
            // 非私有用户可以删除任何数据
            Set<Long> groupIds = new java.util.HashSet<>();
            for (Long id : ids) {
                Card card = cardRepository.findById(id).orElse(null);
                if (card == null) {
                    throw new EntityNotFoundException(Card.class, "卡密", String.valueOf(id));
                }
                if (card.getGroupId() != null) {
                    groupIds.add(card.getGroupId());
                }
            }

            // 删除卡密前释放已占用账号
            releaseAssignedAccounts(new ArrayList<>(cardsByIds(ids)));
            cardRepository.deleteAllById(ids);
            log.info("删除卡密，ID: {}", ids);

            // 更新所有受影响分组的卡密数量
            for (Long groupId : groupIds) {
                updateGroupCardCount(groupId);
            }
        }
    }

    @Override
    public void download(HttpServletResponse response, CardQueryCriteria criteria) throws IOException {
        List<CardDto> list = queryAll(criteria);
        List<Map<String, Object>> data = new ArrayList<>();
        for (CardDto card : list) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("卡密编码", card.getCardCode());
            map.put("卡密名称", card.getCardName());
            map.put("分组名称", card.getGroupName());
            map.put("卡密类型", card.getCardType());
            map.put("状态", card.getStatus());
            map.put("到期时间", card.getExpireTime());
            map.put("最大使用次数", card.getMaxUsage());
            map.put("已使用次数", card.getUsedCount());
            map.put("分配账号ID", card.getAssignedAccountId());
            map.put("备注", card.getRemark());
            map.put("创建时间", card.getCreateTime());
            data.add(map);
        }
        me.zhengjie.utils.FileUtil.downloadExcel(data, response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Retryable(value = {Exception.class}, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public List<CardDto> batchGenerate(CardDto resources) {
        // 参数校验
        if (resources.getGroupId() == null) {
            throw new IllegalArgumentException("分组ID不能为空");
        }
        if (resources.getCount() == null || resources.getCount() <= 0) {
            throw new IllegalArgumentException("生成数量必须大于0");
        }
        if (resources.getCount() > 3000) {
            throw new IllegalArgumentException("单次最多生成3000个卡密");
        }

        // 获取分组信息
        String groupName;
        try {
            groupName = groupService.findById(resources.getGroupId()).getGroupName();
        } catch (Exception e) {
            log.error("获取分组信息失败，groupId: {}", resources.getGroupId(), e);
            throw new IllegalArgumentException("分组不存在");
        }

        int count = resources.getCount();
        String prefix = resources.getPrefix() != null ? resources.getPrefix().toUpperCase().trim() : "";
        int maxUsage = resources.getMaxUsage() != null ? resources.getMaxUsage() : 5;
        Integer validHours = resources.getValidHours();

        // 使用锁防止并发问题
        cardGenerationLock.lock();
        try {
            List<Card> cards = new ArrayList<>();
            Set<String> existingCodes = new HashSet<>(cardRepository.findAllCardCodes());

            int retryCount = 0;
            final int MAX_RETRY = 100;

            for (int i = 0; i < count; i++) {
                String cardCode = generateUniqueCardCode(prefix, existingCodes);

                // 如果生成失败，重试
                while (cardCode == null && retryCount < MAX_RETRY) {
                    try {
                        Thread.sleep(10); // 短暂等待
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("生成卡密被中断", e);
                    }
                    existingCodes = new HashSet<>(cardRepository.findAllCardCodes());
                    cardCode = generateUniqueCardCode(prefix, existingCodes);
                    retryCount++;
                }

                if (cardCode == null) {
                    log.error("生成卡密失败，已达到最大重试次数，已生成: {}/{}", i, count);
                    throw new RuntimeException("生成卡密失败，请稍后重试");
                }

                Card card = new Card();
                card.setCardCode(cardCode);
                card.setCardName(groupName + " - 卡密");
                card.setGroupId(resources.getGroupId());
                card.setGroupName(groupName);
                card.setCardType("批量生成");
                card.setStatus("正常");
                card.setMaxUsage(maxUsage);
                card.setUsedCount(0);
                card.setEnabled(true);

                // 有效期从首次验证分配账号时开始倒计时，生成时不提前写入到期时间。
                if (validHours != null && validHours > 0) {
                    card.setValidHours(validHours);
                }

                cards.add(card);
                existingCodes.add(cardCode); // 添加到已存在集合，防止重复
            }

            // 批量保存
            List<Card> savedCards = cardRepository.saveAll(cards);
            log.info("批量生成卡密成功，数量: {}, 分组: {}", savedCards.size(), groupName);

            // 转换为DTO并返回
            return savedCards.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("批量生成卡密失败", e);
            throw new RuntimeException("批量生成卡密失败: " + e.getMessage(), e);
        } finally {
            cardGenerationLock.unlock();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long useCard(String cardCode) {
        // 参数校验
        if (cardCode == null || cardCode.trim().isEmpty()) {
            throw new IllegalArgumentException("卡密编码不能为空");
        }

        Card card = cardRepository.findByCardCode(cardCode.trim())
            .orElseThrow(() -> new EntityNotFoundException(Card.class, "卡密", cardCode));

        // 验证卡密状态
        validateCardForUse(card);

        // 查找可用账号
        Account account = findAvailableAccount(card.getGroupId());
        if (account == null) {
            throw new RuntimeException("该分组暂无可用账号，请联系管理员");
        }

        // 分配账号
        card.setAssignedAccountId(account.getId());
        card.setUsedCount((card.getUsedCount() != null ? card.getUsedCount() : 0) + 1);
        card.setLastUsedTime(new Date());
        card.setAssignedTime(new Date());

        // 更新状态
        if (card.getUsedCount() >= card.getMaxUsage()) {
            card.setStatus("已用完");
        }

        cardRepository.save(card);

        log.info("卡密使用成功，cardCode: {}, accountId: {}, usedCount: {}",
            cardCode, account.getId(), card.getUsedCount());

        return account.getId();
    }

    @Override
    public CardVerifyDto verifyCard(String cardCode) {
        CardVerifyDto result = new CardVerifyDto();
        result.setCardCode(cardCode);

        try {
            Card card = cardRepository.findByCardCode(cardCode)
                .orElseThrow(() -> new EntityNotFoundException(Card.class, "卡密", cardCode));

            // 基本验证
            if (!card.getEnabled()) {
                result.setGroupId(null);
                return result; // 卡密已禁用
            }

            // 状态验证
            if (!"正常".equals(card.getStatus())) {
                result.setGroupId(null);
                return result; // 卡密状态不正常
            }

            // 过期验证
            if (card.getExpireTime() != null && card.getExpireTime().before(new Date())) {
                result.setGroupId(null);
                return result; // 卡密已过期
            }

            // 使用次数验证
            if (card.getMaxUsage() != null && card.getUsedCount() != null
                && card.getUsedCount() >= card.getMaxUsage()) {
                result.setGroupId(null);
                return result; // 卡密已用完
            }

            // 验证通过
            result.setGroupId(card.getGroupId());
            return result;

        } catch (Exception e) {
            log.error("验证卡密失败，cardCode: {}", cardCode, e);
            result.setGroupId(null);
            return result;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanExpiredCards() {
        try {
            Date cutoffDate = new Date(System.currentTimeMillis() - 30 * 24 * 3600 * 1000L); // 30天前
            List<Card> cards = cardRepository.findAll((root, query, cb) -> cb.and(
                cb.equal(root.get("status"), "已过期"),
                cb.greaterThan(root.get("maxUsage"), 0),
                cb.greaterThanOrEqualTo(root.get("usedCount"), root.get("maxUsage")),
                cb.lessThan(root.get("expireTime"), cutoffDate)
            ));
            releaseAssignedAccounts(cards);
            cardRepository.deleteAll(cards);
            int deletedCount = cards.size();
            log.info("清理过期卡密完成，删除数量: {}", deletedCount);

            return deletedCount;
        } catch (Exception e) {
            log.error("清理过期卡密失败", e);
            throw new RuntimeException("清理过期卡密失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByCriteria(CardQueryCriteria criteria) {
        try {
            // 查询符合条件的卡密
            List<Card> cards = cardRepository.findAll(
                (root, query, cb) -> buildQueryPredicate(root, criteria, cb));

            if (cards.isEmpty()) {
                log.info("根据条件删除卡密，未找到符合条件的卡密");
                return 0;
            }

            // 批量删除前释放已占用账号
            releaseAssignedAccounts(cards);
            List<Long> ids = cards.stream().map(Card::getId).collect(Collectors.toList());
            cardRepository.deleteAllById(ids);

            log.info("根据条件批量删除卡密完成，删除数量: {}", ids.size());
            return ids.size();

        } catch (Exception e) {
            log.error("根据条件删除卡密失败", e);
            throw new RuntimeException("根据条件删除卡密失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteAllExpired() {
        try {
            Date now = new Date();
            List<Card> cards = cardRepository.findAll((root, query, cb) -> cb.and(
                cb.or(
                    cb.equal(root.get("status"), "已过期"),
                    cb.lessThan(root.get("expireTime"), now)
                ),
                cb.greaterThan(root.get("maxUsage"), 0),
                cb.greaterThanOrEqualTo(root.get("usedCount"), root.get("maxUsage"))
            ));
            releaseAssignedAccounts(cards);
            cardRepository.deleteAll(cards);
            int deletedCount = cards.size();
            log.info("删除所有过期卡密完成，删除数量: {}", deletedCount);

            return deletedCount;
        } catch (Exception e) {
            log.error("删除所有过期卡密失败", e);
            throw new RuntimeException("删除所有过期卡密失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateExpiredStatus() {
        try {
            // 更新过期的卡密状态
            String jpql = "UPDATE Card c SET c.status = '已过期' WHERE c.status = '正常' " +
                        "AND c.expireTime IS NOT NULL AND c.expireTime < :now";

            Query query = entityManager.createQuery(jpql);
            query.setParameter("now", new Date());

            int updatedCount = query.executeUpdate();
            log.info("更新过期卡密状态完成，更新数量: {}", updatedCount);

            return updatedCount;
        } catch (Exception e) {
            log.error("更新过期卡密状态失败", e);
            throw new RuntimeException("更新过期卡密状态失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getCardStatistics(Long cardId) {
        Map<String, Object> stats = new LinkedHashMap<>();

        Card card = cardRepository.findById(cardId)
            .orElseThrow(() -> new EntityNotFoundException(Card.class, "卡密", String.valueOf(cardId)));

        stats.put("cardCode", card.getCardCode());
        stats.put("cardName", card.getCardName());
        stats.put("groupName", card.getGroupName());
        stats.put("status", card.getStatus());
        stats.put("maxUsage", card.getMaxUsage());
        stats.put("usedCount", card.getUsedCount() != null ? card.getUsedCount() : 0);
        stats.put("remainingUsage", card.getMaxUsage() - (card.getUsedCount() != null ? card.getUsedCount() : 0));
        stats.put("expireTime", card.getExpireTime());
        stats.put("assignedAccountId", card.getAssignedAccountId());
        stats.put("assignedTime", card.getAssignedTime());
        stats.put("lastUsedTime", card.getLastUsedTime());
        stats.put("createTime", card.getCreateTime());

        // 计算使用率
        if (card.getMaxUsage() != null && card.getMaxUsage() > 0) {
            int usedCount = card.getUsedCount() != null ? card.getUsedCount() : 0;
            double usageRate = (double) usedCount / card.getMaxUsage() * 100;
            stats.put("usageRate", String.format("%.2f%%", usageRate));
        } else {
            stats.put("usageRate", "N/A");
        }

        // 判断是否即将过期
        if (card.getExpireTime() != null) {
            long daysUntilExpiry = (card.getExpireTime().getTime() - System.currentTimeMillis()) / (24 * 3600 * 1000);
            stats.put("daysUntilExpiry", daysUntilExpiry);
            stats.put("isExpiringSoon", daysUntilExpiry <= 7 && daysUntilExpiry >= 0);
        } else {
            stats.put("daysUntilExpiry", null);
            stats.put("isExpiringSoon", false);
        }

        return stats;
    }

    /**
     * 生成唯一卡密编码
     */
    private String generateUniqueCardCode(String prefix, Set<String> existingCodes) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // 排除易混淆字符
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 尝试生成唯一编码，最多尝试10次
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder randomPart = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                randomPart.append(chars.charAt(random.nextInt(chars.length())));
            }

            // 智能拼接：如果前缀为空，直接使用随机码；否则判断是否需要添加连接符
            String cardCode;
            if (prefix.isEmpty()) {
                cardCode = randomPart.toString();
            } else {
                // 检查前缀是否已经以连接符结尾（如 -, =, _, ?, / 等），如果是则不添加 -
                String lastChar = prefix.substring(prefix.length() - 1);
                if (lastChar.matches("[\\-=_?/&\\.]")) {
                    // 前缀已包含连接符，直接拼接
                    cardCode = prefix + randomPart.toString();
                } else {
                    // 前缀不包含连接符，添加 - 作为连接符
                    cardCode = prefix + "-" + randomPart.toString();
                }
            }

            if (!existingCodes.contains(cardCode)) {
                return cardCode;
            }
        }

        return null; // 生成失败
    }

    /**
     * 查找可用账号
     */
    private Account findAvailableAccount(Long groupId) {
        // 查找该分组下所有状态为"正常"且未过期的账号（直接在查询条件中过滤）
        List<Account> accounts = accountRepository.findActiveAccountsByGroupId(groupId, "正常", new Date());

        if (accounts.isEmpty()) {
            return null;
        }

        // 过滤出启用的账号
        List<Account> enabledAccounts = new java.util.ArrayList<>();
        for (Account account : accounts) {
            if (account.getEnabled() != null && account.getEnabled()) {
                enabledAccounts.add(account);
            }
        }

        if (enabledAccounts.isEmpty()) {
            return null;
        }

        // 优先选择当前在线数未达到最大值的账号
        for (Account account : enabledAccounts) {
            if (account.getCurrentOnline() == null ||
                account.getCurrentOnline() < (account.getMaxOnline() != null ? account.getMaxOnline() : 1)) {
                return account;
            }
        }

        // 如果都满了，随机选择一个
        return enabledAccounts.get(ThreadLocalRandom.current().nextInt(enabledAccounts.size()));
    }

    /**
     * 验证卡密是否可以使用
     */
    private void validateCardForUse(Card card) {
        if (!card.getEnabled()) {
            throw new CardDisabledException(card.getCardCode());
        }

        if (!"正常".equals(card.getStatus())) {
            throw new RuntimeException("卡密状态异常: " + card.getStatus());
        }

        if (card.getExpireTime() != null && card.getExpireTime().before(new Date())) {
            throw new CardExpiredException(card.getCardCode());
        }

        if (card.getMaxUsage() != null && card.getUsedCount() != null
            && card.getUsedCount() >= card.getMaxUsage()) {
            throw new CardUsageLimitException(card.getCardCode(), card.getMaxUsage());
        }
    }

    /**
     * 验证卡密DTO
     */
    private void validateCardDto(CardDto resources) {
        if (resources.getCardCode() == null || resources.getCardCode().trim().isEmpty()) {
            throw new IllegalArgumentException("卡密编码不能为空");
        }
        if (resources.getCardName() == null || resources.getCardName().trim().isEmpty()) {
            throw new IllegalArgumentException("卡密名称不能为空");
        }
        if (resources.getGroupId() == null) {
            throw new IllegalArgumentException("分组不能为空");
        }
        if (resources.getMaxUsage() != null && resources.getMaxUsage() <= 0) {
            throw new IllegalArgumentException("最大使用次数必须大于0");
        }
    }

    /**
     * 更新分组的卡密数量
     */
    private void updateGroupCardCount(Long groupId) {
        if (groupId == null) {
            return;
        }

        try {
            me.zhengjie.modules.group.domain.Group group = groupRepository.findById(groupId).orElse(null);
            if (group != null) {
                // 更新卡密总数
                int cardCount = (int) cardRepository.countByGroupId(groupId);
                group.setCardCount(cardCount);

                // 更新使用中卡密数量（已使用次数 > 0）
                int usedCardCount = (int) cardRepository.countByGroupIdAndUsedCountGreaterThan(groupId, 0);
                group.setUsedCardCount(usedCardCount);

                groupRepository.save(group);
                log.info("更新分组卡密数量，groupId: {}, cardCount: {}, usedCardCount: {}",
                    groupId, cardCount, usedCardCount);
            }
        } catch (Exception e) {
            log.error("更新分组卡密数量失败，groupId: {}", groupId, e);
        }
    }

    private List<Card> cardsByIds(Set<Long> ids) {
        return cardRepository.findAllById(ids);
    }

    private void releaseAssignedAccounts(List<Card> cards) {
        if (cards == null || cards.isEmpty()) {
            return;
        }
        Map<Long, Long> assignedCountByAccount = cards.stream()
            .map(Card::getAssignedAccountId)
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(id -> id, Collectors.counting()));

        for (Map.Entry<Long, Long> entry : assignedCountByAccount.entrySet()) {
            accountRepository.findById(entry.getKey()).ifPresent(account -> {
                int currentOnline = account.getCurrentOnline() != null ? account.getCurrentOnline() : 0;
                int releaseCount = entry.getValue().intValue();
                account.setCurrentOnline(Math.max(0, currentOnline - releaseCount));
                accountRepository.save(account);
                log.info("释放账号在线占用，accountId: {}, releaseCount: {}, currentOnline: {}",
                    account.getId(), releaseCount, account.getCurrentOnline());
            });
        }
    }

    private void mergeCard(Card card, CardDto resources) {
        card.setCardCode(resources.getCardCode());
        card.setCardName(resources.getCardName());
        card.setGroupId(resources.getGroupId());
        card.setGroupName(resources.getGroupName());
        card.setCardType(resources.getCardType());
        card.setStatus(resources.getStatus());
        card.setMaxUsage(resources.getMaxUsage());
        card.setValidHours(resources.getValidHours());
        card.setExpireTime(resources.getExpireTime());
        card.setRemark(resources.getRemark());
    }

    private void normalizeCardValidity(Card card) {
        Integer usedCount = card.getUsedCount() != null ? card.getUsedCount() : 0;
        Integer maxUsage = card.getMaxUsage() != null ? card.getMaxUsage() : 1;
        card.setUsedCount(usedCount);
        card.setMaxUsage(maxUsage);

        if (card.getAssignedTime() == null) {
            // 未首次使用前，到期时间必须为空；首次验证分配账号时再开始倒计时。
            card.setExpireTime(null);
        } else if (card.getValidHours() != null && card.getValidHours() > 0) {
            long expireTimeMillis = card.getAssignedTime().getTime()
                + card.getValidHours().longValue() * 60 * 60 * 1000;
            card.setExpireTime(new Date(expireTimeMillis));
        }

        if (card.getExpireTime() != null && card.getExpireTime().before(new Date())) {
            card.setStatus("已过期");
            return;
        }

        if (usedCount >= maxUsage) {
            card.setStatus("已用完");
            return;
        }

        if ("已过期".equals(card.getStatus()) || "已用完".equals(card.getStatus())) {
            card.setStatus("正常");
        }
    }

    private CardDto toDto(Card card) {
        CardDto dto = new CardDto();
        BeanUtil.copyProperties(card, dto, "createTime", "updateTime");

        // 查询分配的账号名称
        if (card.getAssignedAccountId() != null) {
            accountRepository.findById(card.getAssignedAccountId()).ifPresent(account -> {
                dto.setAssignedAccountName(account.getAccountName());
            });
        }

        return dto;
    }

    private Card toEntity(CardDto dto) {
        Card card = new Card();
        BeanUtil.copyProperties(dto, card, "id", "createTime", "createBy", "updateBy", "updateTime");
        return card;
    }
}
