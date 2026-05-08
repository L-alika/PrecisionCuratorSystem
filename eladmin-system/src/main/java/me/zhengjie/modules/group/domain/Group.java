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
package me.zhengjie.modules.group.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import me.zhengjie.base.BaseEntity;
import me.zhengjie.modules.group.service.dto.GroupDto;

import javax.persistence.*;

/**
 * 分组实体类
 * @author Alika
 * @date 2024-04-08
 */
@Entity
@Getter
@Setter
@Table(name = "sys_group")
@ApiModel(value = "Group", description = "分组")
public class Group extends BaseEntity {

    @ApiModelProperty(value = "分组ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long id;

    @ApiModelProperty(value = "分组编码")
    @Column(name = "group_code", unique = true, nullable = false, length = 50)
    private String groupCode;

    @ApiModelProperty(value = "分组名称")
    @Column(name = "group_name", nullable = false, length = 100)
    private String groupName;

    @ApiModelProperty(value = "默认时长（小时）")
    @Column(name = "default_duration", nullable = false)
    private Double defaultDuration;

    @ApiModelProperty(value = "图文教程URL")
    @Column(name = "text_tutorial", length = 500)
    private String textTutorial;

    @ApiModelProperty(value = "视频教程URL")
    @Column(name = "video_tutorial", length = 500)
    private String videoTutorial;

    @ApiModelProperty(value = "账号数量")
    @Column(name = "account_count")
    private Integer accountCount = 0;

    @ApiModelProperty(value = "卡密数量")
    @Column(name = "card_count")
    private Integer cardCount = 0;

    @ApiModelProperty(value = "使用中卡密数量")
    @Column(name = "used_card_count")
    private Integer usedCardCount = 0;

    @ApiModelProperty(value = "备注")
    @Column(name = "remark", length = 500)
    private String remark;
}
