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
package me.zhengjie.modules.group.service;

import me.zhengjie.modules.group.domain.Group;
import me.zhengjie.modules.group.service.dto.GroupDto;
import me.zhengjie.modules.group.service.dto.GroupQueryCriteria;
import org.springframework.data.domain.Pageable;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * 分组Service接口
 * @author Alika
 * @date 2024-04-08
 */
public interface GroupService {

    /**
     * 查询分组数据
     */
    Object queryAll(GroupQueryCriteria criteria, Pageable pageable);

    /**
     * 查询所有分组
     */
    List<GroupDto> queryAll(GroupQueryCriteria criteria);

    /**
     * 根据ID查询
     */
    GroupDto findById(Long id);

    /**
     * 创建分组
     */
    GroupDto create(GroupDto resources);

    /**
     * 更新分组
     */
    GroupDto update(GroupDto resources);

    /**
     * 删除分组
     */
    void delete(Set<Long> ids);

    /**
     * 导出分组
     */
    void download(HttpServletResponse response, GroupQueryCriteria criteria) throws IOException;
}
