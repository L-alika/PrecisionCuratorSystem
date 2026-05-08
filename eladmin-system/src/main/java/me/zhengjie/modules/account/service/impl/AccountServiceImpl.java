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
package me.zhengjie.modules.account.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import lombok.RequiredArgsConstructor;
import me.zhengjie.exception.EntityExistException;
import me.zhengjie.modules.account.domain.Account;
import me.zhengjie.modules.account.repository.AccountRepository;
import me.zhengjie.modules.account.service.AccountService;
import me.zhengjie.modules.account.service.dto.AccountDto;
import me.zhengjie.modules.account.service.dto.AccountQueryCriteria;
import me.zhengjie.modules.group.service.GroupService;
import me.zhengjie.utils.PageUtil;
import me.zhengjie.utils.QueryHelp;
import me.zhengjie.utils.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import javax.persistence.criteria.Predicate;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 账号Service实现
 * @author Alika
 * @date 2024-04-08
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final GroupService groupService;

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

            // 可选：如果需要基于角色判断，可以从JWT token中解析
            // 或者从数据库重新查询用户信息
            // 这里为了简化，只基于用户名判断

        } catch (Exception e) {
            // 如果获取用户信息失败，默认为非私有用户
            System.err.println("判断私有用户失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Object queryAll(AccountQueryCriteria criteria, Pageable pageable) {
        // 查询前自动更新过期账号状态
        updateExpiredStatus();

        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        Page<Account> page = accountRepository.findAll(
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
            }, pageable);
        return PageUtil.toPage(page.map(this::toDto));
    }

    @Override
    public List<AccountDto> queryAll(AccountQueryCriteria criteria) {
        // 查询前自动更新过期账号状态
        updateExpiredStatus();

        // 判断当前用户是否为私有用户
        boolean isPrivateUser = isPrivateUser();

        return accountRepository.findAll(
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
    public AccountDto findById(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("账号不存在"));

        // 如果是私有用户，只能访问自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(account.getCreateBy())) {
                throw new IllegalArgumentException("账号不存在");
            }
        }

        return toDto(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountDto create(AccountDto resources) {
        // 检查账号编码是否已存在
        if (accountRepository.findByAccountCode(resources.getAccountCode()).isPresent()) {
            throw new EntityExistException(Account.class, "accountCode", resources.getAccountCode());
        }

        // 获取分组名称
        if (resources.getGroupId() != null) {
            String groupName = groupService.findById(resources.getGroupId()).getGroupName();
            resources.setGroupName(groupName);
        }

        Account account = toEntity(resources);
        normalizeAccountStatus(account);
        return toDto(accountRepository.save(account));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountDto update(AccountDto resources) {
        Account account = accountRepository.findById(resources.getId())
            .orElseThrow(() -> new IllegalArgumentException("账号不存在"));

        // 如果是私有用户，只能修改自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            if (!currentUsername.equals(account.getCreateBy())) {
                throw new IllegalArgumentException("账号不存在");
            }
        }

        // 检查账号编码是否被其他账号使用
        if (!account.getAccountCode().equals(resources.getAccountCode())) {
            if (accountRepository.findByAccountCode(resources.getAccountCode()).isPresent()) {
                throw new EntityExistException(Account.class, "accountCode", resources.getAccountCode());
            }
        }

        // 获取分组名称
        if (resources.getGroupId() != null) {
            String groupName = groupService.findById(resources.getGroupId()).getGroupName();
            resources.setGroupName(groupName);
        }

        Account updatedAccount = toEntity(resources);
        updatedAccount.setId(account.getId());
        updatedAccount.setCreateBy(account.getCreateBy());
        updatedAccount.setCreateTime(account.getCreateTime());

        normalizeAccountStatus(updatedAccount);

        return toDto(accountRepository.save(updatedAccount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(java.util.Set<Long> ids) {
        // 如果是私有用户，只能删除自己创建的数据
        if (isPrivateUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername();
            for (Long id : ids) {
                Account account = accountRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("账号不存在"));
                if (!currentUsername.equals(account.getCreateBy())) {
                    throw new IllegalArgumentException("账号不存在");
                }
                accountRepository.deleteById(id);
            }
        } else {
            // 非私有用户可以删除任何数据
            for (Long id : ids) {
                accountRepository.deleteById(id);
            }
        }
    }

    @Override
    public void download(HttpServletResponse response, AccountQueryCriteria criteria) throws IOException {
        List<AccountDto> list = queryAll(criteria);
        List<Map<String, Object>> data = new ArrayList<>();
        for (AccountDto account : list) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("账号编码", account.getAccountCode());
            map.put("账号名称", account.getAccountName());
            map.put("分组名称", account.getGroupName());
            map.put("账号类型", account.getAccountType());
            map.put("状态", account.getStatus());
            map.put("VIP到期时间", account.getExpireTime());
            map.put("最大在线数", account.getMaxOnline());
            map.put("当前在线数", account.getCurrentOnline());
            map.put("备注", account.getRemark());
            map.put("创建时间", account.getCreateTime());
            data.add(map);
        }
        me.zhengjie.utils.FileUtil.downloadExcel(data, response);
    }

    private AccountDto toDto(Account account) {
        AccountDto dto = new AccountDto();
        BeanUtil.copyProperties(account, dto, "updateTime");
        return dto;
    }

    private Account toEntity(AccountDto dto) {
        Account account = new Account();
        BeanUtil.copyProperties(dto, account, "id", "createTime", "createBy", "updateBy", "updateTime");
        return account;
    }

    private void normalizeAccountStatus(Account account) {
        if (account.getExpireTime() != null && account.getExpireTime().before(new Date())) {
            account.setStatus("过期");
            return;
        }

        if ("过期".equals(account.getStatus())) {
            account.setStatus("正常");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpiredStatus() {
        // 查询所有状态为"正常"且有到期时间的账号
        List<Account> accounts = accountRepository.findAll();
        Date now = new Date();

        // 收集需要更新的账号
        List<Account> expiredAccounts = new ArrayList<>();
        for (Account account : accounts) {
            // 只更新状态为"正常"的账号
            if ("正常".equals(account.getStatus()) && account.getExpireTime() != null) {
                // 如果到期时间早于当前时间，更新状态为"过期"
                if (account.getExpireTime().before(now)) {
                    account.setStatus("过期");
                    expiredAccounts.add(account);
                }
            }
        }

        // 批量保存更新的账号
        if (!expiredAccounts.isEmpty()) {
            accountRepository.saveAll(expiredAccounts);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpiredAccounts() {
        // 查询所有过期的账号
        List<Account> accounts = accountRepository.findAll();
        Date now = new Date();
        int deletedCount = 0;

        for (Account account : accounts) {
            // 删除状态为"过期"的账号，或者到期时间已到且状态不是"正常"的账号
            boolean isExpired = "过期".equals(account.getStatus());
            boolean isTimeExpired = account.getExpireTime() != null && account.getExpireTime().before(now);
            boolean isNotNormal = !"正常".equals(account.getStatus());

            if ((isExpired || (isTimeExpired && isNotNormal))) {
                accountRepository.deleteById(account.getId());
                deletedCount++;
            }
        }
    }
}
