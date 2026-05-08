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
package me.zhengjie.modules.group.repository;

import me.zhengjie.modules.group.domain.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * 分组Repository
 * @author Alika
 * @date 2024-04-08
 */
public interface GroupRepository extends JpaRepository<Group, Long>, JpaSpecificationExecutor<Group> {

    /**
     * 根据分组编码查询
     */
    Optional<Group> findByGroupCode(String groupCode);

    /**
     * 根据分组名称查询
     */
    Optional<Group> findByGroupName(String groupName);

    /**
     * 检查分组编码是否存在
     */
    boolean existsByGroupCode(String groupCode);

    /**
     * 检查分组名称是否存在
     */
    boolean existsByGroupName(String groupName);

    /**
     * 检查分组编码是否存在（排除指定ID）
     */
    @Query("select case when count(g) > 0 then true else false end from Group g where g.groupCode = ?1 and g.id <> ?2")
    boolean existsByGroupCodeAndIdNot(String groupCode, Long id);

    /**
     * 检查分组名称是否存在（排除指定ID）
     */
    @Query("select case when count(g) > 0 then true else false end from Group g where g.groupName = ?1 and g.id <> ?2")
    boolean existsByGroupNameAndIdNot(String groupName, Long id);
}
