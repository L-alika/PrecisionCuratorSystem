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
package me.zhengjie.modules.group.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.RequiredArgsConstructor;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.account.repository.AccountRepository;
import me.zhengjie.modules.card.repository.CardRepository;
import me.zhengjie.modules.group.domain.Group;
import me.zhengjie.modules.group.repository.GroupRepository;
import me.zhengjie.modules.group.service.GroupService;
import me.zhengjie.modules.group.service.dto.GroupDto;
import me.zhengjie.modules.group.service.dto.GroupQueryCriteria;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分组Service实现
 * @author Alika
 * @date 2024-04-08
 */
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;

    /**
     * 判断当前用户是否为私有用户
     * 私有用户只能看到自己创建的数据
     */
    private boolean isPrivateUser() {
        try {
            String currentUsername = SecurityUtils.getCurrentUsername();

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

    @Override
    public Object queryAll(GroupQueryCriteria criteria, Pageable pageable) {
        // 根据排序参数创建排序
        Sort sort = createSort(criteria.getSortBy());
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        Page<Group> page = groupRepository.findAll(
            (root, query, cb) -> {
                // 先应用基础查询条件
                Predicate basicPredicate = QueryHelp.getPredicate(root, criteria, cb);

                // 如果是私有用户，只查询自己创建的数据
                if (isPrivateUser) {
                    String currentUsername = SecurityUtils.getCurrentUsername();
                    Predicate privateUserPredicate = cb.equal(root.get("createBy"), currentUsername);
                    return cb.and(basicPredicate, privateUserPredicate);
                }

                // 管理员和其他用户：排除私有用户创建的数据
                // 私有用户的数据对其他用户是不可见的
                Predicate notPrivateUserPredicate = cb.notLike(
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
            }, sortedPageable);
        return PageUtil.toPage(page.map(this::toDto));
    }

    /**
     * 根据排序参数创建Sort对象
     */
    private Sort createSort(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createTime");
        }

        switch (sortBy) {
            case "groupName":
                return Sort.by(Sort.Direction.ASC, "groupName");
            case "accountCount":
                return Sort.by(Sort.Direction.DESC, "accountCount");
            case "createTime":
            default:
                return Sort.by(Sort.Direction.DESC, "createTime");
        }
    }

    @Override
    public List<GroupDto> queryAll(GroupQueryCriteria criteria) {
        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        return groupRepository.findAll(
            (root, query, cb) -> {
                // 先应用基础查询条件
                Predicate basicPredicate = QueryHelp.getPredicate(root, criteria, cb);

                // 如果是私有用户，只查询自己创建的数据
                if (isPrivateUser) {
                    String currentUsername = SecurityUtils.getCurrentUsername();
                    Predicate privateUserPredicate = cb.equal(root.get("createBy"), currentUsername);
                    return cb.and(basicPredicate, privateUserPredicate);
                }

                // 管理员和其他用户：排除私有用户创建的数据
                // 私有用户的数据对其他用户是不可见的
                Predicate notPrivateUserPredicate = cb.notLike(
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

    @Override
    public GroupDto findById(Long id) {
        Group group = groupRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("分组不存在"));

        // 如果是私有用户，只能访问自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(group.getCreateBy())) {
                throw new IllegalArgumentException("分组不存在");
            }
        }

        return toDto(group);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupDto create(GroupDto resources) {
        // 检查分组编码是否已存在
        if (groupRepository.findByGroupCode(resources.getGroupCode()).isPresent()) {
            throw new EntityExistException(Group.class, "groupCode", resources.getGroupCode());
        }

        // 检查分组名称是否已存在
        if (groupRepository.findByGroupName(resources.getGroupName()).isPresent()) {
            throw new EntityExistException(Group.class, "groupName", resources.getGroupName());
        }

        Group group = toEntity(resources);
        return toDto(groupRepository.save(group));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupDto update(GroupDto resources) {
        Group group = groupRepository.findById(resources.getId())
            .orElseThrow(() -> new IllegalArgumentException("分组不存在"));

        // 如果是私有用户，只能修改自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(group.getCreateBy())) {
                throw new IllegalArgumentException("分组不存在");
            }
        }

        // 检查分组编码是否被其他分组使用
        if (!group.getGroupCode().equals(resources.getGroupCode())) {
            if (groupRepository.findByGroupCode(resources.getGroupCode()).isPresent()) {
                throw new EntityExistException(Group.class, "groupCode", resources.getGroupCode());
            }
        }

        // 检查分组名称是否被其他分组使用
        if (!group.getGroupName().equals(resources.getGroupName())) {
            if (groupRepository.findByGroupName(resources.getGroupName()).isPresent()) {
                throw new EntityExistException(Group.class, "groupName", resources.getGroupName());
            }
        }

        Group updatedGroup = toEntity(resources);
        updatedGroup.setId(group.getId());
        updatedGroup.setCreateBy(group.getCreateBy());
        updatedGroup.setCreateTime(group.getCreateTime());
        return toDto(groupRepository.save(updatedGroup));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(java.util.Set<Long> ids) {
        // 如果是私有用户，只能删除自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            for (Long id : ids) {
                Group group = groupRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("分组不存在"));

                if (!currentUsername.equals(group.getCreateBy())) {
                    throw new IllegalArgumentException("分组不存在");
                }

                // 检查是否有关联的账号
                long accountCount = accountRepository.countByGroupId(id);
                if (accountCount > 0) {
                    throw new IllegalArgumentException("该分组下还有 " + accountCount + " 个账号，无法删除。请先删除或转移这些账号。");
                }

                // 检查是否有关联的卡密
                long cardCount = cardRepository.countByGroupId(id);
                if (cardCount > 0) {
                    throw new IllegalArgumentException("该分组下还有 " + cardCount + " 个卡密，无法删除。请先删除或转移这些卡密。");
                }

                groupRepository.deleteById(id);
            }
        } else {
            // 非私有用户可以删除任何数据
            for (Long id : ids) {
                Group group = groupRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("分组不存在"));

                // 检查是否有关联的账号
                long accountCount = accountRepository.countByGroupId(id);
                if (accountCount > 0) {
                    throw new IllegalArgumentException("该分组下还有 " + accountCount + " 个账号，无法删除。请先删除或转移这些账号。");
                }

                // 检查是否有关联的卡密
                long cardCount = cardRepository.countByGroupId(id);
                if (cardCount > 0) {
                    throw new IllegalArgumentException("该分组下还有 " + cardCount + " 个卡密，无法删除。请先删除或转移这些卡密。");
                }

                groupRepository.deleteById(id);
            }
        }
    }

    @Override
    public void download(HttpServletResponse response, GroupQueryCriteria criteria) throws IOException {
        List<GroupDto> list = queryAll(criteria);
        List<Map<String, Object>> data = new ArrayList<>();
        for (GroupDto group : list) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("分组编码", group.getGroupCode());
            map.put("分组名称", group.getGroupName());
            map.put("可用时长(小时)", group.getDefaultDuration());
            map.put("账号数量", group.getAccountCount());
            data.add(map);
        }
        me.zhengjie.utils.FileUtil.downloadExcel(data, response);
    }

    private GroupDto toDto(Group group) {
        GroupDto dto = new GroupDto();
        BeanUtil.copyProperties(group, dto, "createTime", "updateTime");

        // 实时统计账号数量
        dto.setAccountCount((int) accountRepository.countByGroupId(group.getId()));

        // 实时统计卡密数量
        dto.setCardCount((int) cardRepository.countByGroupId(group.getId()));

        // 实时统计使用中卡密数量（已使用次数 > 0）
        dto.setUsedCardCount((int) cardRepository.countByGroupIdAndUsedCountGreaterThan(group.getId(), 0));

        return dto;
    }

    private Group toEntity(GroupDto dto) {
        Group group = new Group();
        BeanUtil.copyProperties(dto, group, "id", "createTime", "createBy", "updateBy", "updateTime");
        return group;
    }
}
