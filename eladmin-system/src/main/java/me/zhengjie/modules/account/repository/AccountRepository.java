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
package me.zhengjie.modules.account.repository;

import me.zhengjie.modules.account.domain.Account;
import me.zhengjie.modules.account.service.dto.AccountQueryCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * 账号Repository
 * @author Alika
 * @date 2024-04-08
 */
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {

    /**
     * 根据账号编码查询
     */
    java.util.Optional<Account> findByAccountCode(String accountCode);

    /**
     * 统计指定分组下的账号数量
     * @param groupId 分组ID
     * @return 账号数量
     */
    long countByGroupId(Long groupId);

    /**
     * 查找指定分组下的可用账号
     * @param groupId 分组ID
     * @param enabled 是否启用
     * @param status 状态
     * @param pageable 分页参数
     * @return 账号列表
     */
    Page<Account> findByGroupIdAndEnabledAndStatus(Long groupId, Boolean enabled, String status, Pageable pageable);

    /**
     * 查找所有可用账号
     * @param enabled 是否启用
     * @param status 状态
     * @param pageable 分页参数
     * @return 账号列表
     */
    Page<Account> findByEnabledAndStatus(Boolean enabled, String status, Pageable pageable);

    /**
     * 根据分组ID和状态查询账号（非分页）
     * @param groupId 分组ID
     * @param status 状态
     * @return 账号列表
     */
    List<Account> findByGroupIdAndStatus(Long groupId, String status);

    /**
     * 查找指定分组下状态正常且未过期的账号
     * @param groupId 分组ID
     * @param status 状态
     * @param now 当前时间
     * @return 账号列表
     */
    @Query("SELECT a FROM Account a WHERE a.groupId = :groupId AND a.status = :status " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now)")
    List<Account> findActiveAccountsByGroupId(@Param("groupId") Long groupId,
                                              @Param("status") String status,
                                              @Param("now") java.util.Date now);

    /**
     * 查找所有状态正常且未过期的账号
     * @param status 状态
     * @param now 当前时间
     * @return 账号列表
     */
    @Query("SELECT a FROM Account a WHERE a.status = :status " +
           "AND (a.expireTime IS NULL OR a.expireTime > :now)")
    List<Account> findActiveAccounts(@Param("status") String status,
                                     @Param("now") java.util.Date now);
}
