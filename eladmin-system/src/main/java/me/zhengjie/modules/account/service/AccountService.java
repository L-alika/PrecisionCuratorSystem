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
package me.zhengjie.modules.account.service;

import me.zhengjie.modules.account.service.dto.AccountDto;
import me.zhengjie.modules.account.service.dto.AccountQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * 账号Service接口
 * @author Alika
 * @date 2024-04-08
 */
public interface AccountService {

    /**
     * 查询账号数据
     */
    Object queryAll(AccountQueryCriteria criteria, Pageable pageable);

    /**
     * 查询所有账号
     */
    List<AccountDto> queryAll(AccountQueryCriteria criteria);

    /**
     * 根据ID查询
     */
    AccountDto findById(Long id);

    /**
     * 创建账号
     */
    AccountDto create(AccountDto resources);

    /**
     * 更新账号
     */
    AccountDto update(AccountDto resources);

    /**
     * 删除账号
     */
    void delete(Set<Long> ids);

    /**
     * 导出账号
     */
    void download(HttpServletResponse response, AccountQueryCriteria criteria) throws IOException;

    /**
     * 更新过期账号状态
     */
    void updateExpiredStatus();

    /**
     * 删除所有过期账号
     */
    void deleteExpiredAccounts();
}
