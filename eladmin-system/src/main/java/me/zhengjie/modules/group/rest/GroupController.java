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
package me.zhengjie.modules.group.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.group.domain.Group;
import me.zhengjie.modules.group.service.GroupService;
import me.zhengjie.modules.group.service.dto.GroupDto;
import me.zhengjie.modules.group.service.dto.GroupQueryCriteria;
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
 * 分组Controller
 * @author Alika
 * @date 2024-04-08
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "系统：分组管理")
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    @Log("查询分组")
    @ApiOperation("查询分组")
    @GetMapping
    public ResponseEntity<Object> query(GroupQueryCriteria criteria, Pageable pageable) {
        return new ResponseEntity<>(groupService.queryAll(criteria, pageable), HttpStatus.OK);
    }

    @Log("查询分组")
    @ApiOperation("查询分组所有数据")
    @GetMapping(value = "/all")
    public ResponseEntity<Object> queryAll(GroupQueryCriteria criteria) {
        return new ResponseEntity<>(groupService.queryAll(criteria), HttpStatus.OK);
    }

    @Log("查询分组")
    @ApiOperation("查询分组详情")
    @GetMapping(value = "/{id}")
    public ResponseEntity<Object> findById(@PathVariable Long id) {
        return new ResponseEntity<>(groupService.findById(id), HttpStatus.OK);
    }

    @Log("新增分组")
    @ApiOperation("新增分组")
    @PostMapping
    @PreAuthorize("@el.check('group:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody GroupDto resources) {
        return new ResponseEntity<>(groupService.create(resources), HttpStatus.CREATED);
    }

    @Log("修改分组")
    @ApiOperation("修改分组")
    @PutMapping
    @PreAuthorize("@el.check('group:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody GroupDto resources) {
        return new ResponseEntity<>(groupService.update(resources), HttpStatus.OK);
    }

    @Log("删除分组")
    @ApiOperation("删除分组")
    @DeleteMapping
    @PreAuthorize("@el.check('group:del')")
    public ResponseEntity<Object> delete(@RequestBody Set<Long> ids) {
        groupService.delete(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Log("导出分组数据")
    @ApiOperation("导出分组数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('group:list')")
    public void download(HttpServletResponse response, GroupQueryCriteria criteria) throws IOException {
        groupService.download(response, criteria);
    }
}
