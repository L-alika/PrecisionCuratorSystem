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
package me.zhengjie.modules.account.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.account.service.AccountService;
import me.zhengjie.modules.account.service.dto.AccountDto;
import me.zhengjie.modules.account.service.dto.AccountQueryCriteria;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * 账号Controller
 * @author Alika
 * @date 2024-04-08
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "系统：账号管理")
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    @Log("查询账号")
    @ApiOperation("查询账号")
    @GetMapping
    public ResponseEntity<Object> query(AccountQueryCriteria criteria, Pageable pageable) {
        return new ResponseEntity<>(accountService.queryAll(criteria, pageable), HttpStatus.OK);
    }

    @Log("查询账号")
    @ApiOperation("查询账号所有数据")
    @GetMapping(value = "/all")
    public ResponseEntity<Object> queryAll(AccountQueryCriteria criteria) {
        return new ResponseEntity<>(accountService.queryAll(criteria), HttpStatus.OK);
    }

    @Log("查询账号")
    @ApiOperation("查询账号详情")
    @GetMapping(value = "/{id}")
    public ResponseEntity<Object> findById(@PathVariable Long id) {
        return new ResponseEntity<>(accountService.findById(id), HttpStatus.OK);
    }

    @Log("新增账号")
    @ApiOperation("新增账号")
    @PostMapping
    @PreAuthorize("@el.check('account:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody AccountDto resources) {
        return new ResponseEntity<>(accountService.create(resources), HttpStatus.CREATED);
    }

    @Log("修改账号")
    @ApiOperation("修改账号")
    @PutMapping
    @PreAuthorize("@el.check('account:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody AccountDto resources) {
        return new ResponseEntity<>(accountService.update(resources), HttpStatus.OK);
    }

    @Log("删除账号")
    @ApiOperation("删除账号")
    @DeleteMapping
    @PreAuthorize("@el.check('account:del')")
    public ResponseEntity<Object> delete(@RequestBody Set<Long> ids) {
        accountService.delete(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Log("导出账号数据")
    @ApiOperation("导出账号数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('account:list')")
    public void download(HttpServletResponse response, AccountQueryCriteria criteria) throws IOException {
        accountService.download(response, criteria);
    }

    @Log("更新过期账号状态")
    @ApiOperation("更新过期账号状态")
    @PutMapping(value = "/update-expired")
    @PreAuthorize("@el.check('account:edit')")
    public ResponseEntity<Object> updateExpiredStatus() {
        accountService.updateExpiredStatus();
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Log("删除过期账号")
    @ApiOperation("删除过期账号")
    @DeleteMapping(value = "/delete-expired")
    @PreAuthorize("@el.check('account:del')")
    public ResponseEntity<Object> deleteExpiredAccounts() {
        accountService.deleteExpiredAccounts();
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
