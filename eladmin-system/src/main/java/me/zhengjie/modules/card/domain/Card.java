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
package me.zhengjie.modules.card.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import me.zhengjie.base.BaseEntity;
import me.zhengjie.modules.card.service.dto.CardDto;

import javax.persistence.*;
import java.util.Date;

/**
 * 卡密实体类
 * @author Alika
 * @date 2024-04-08
 */
@Entity
@Getter
@Setter
@Table(name = "sys_card")
@ApiModel(value = "Card", description = "卡密")
public class Card extends BaseEntity {

    @ApiModelProperty(value = "卡密ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long id;

    @ApiModelProperty(value = "卡密编码")
    @Column(name = "card_code", unique = true, nullable = false, length = 50)
    private String cardCode;

    @ApiModelProperty(value = "卡密名称")
    @Column(name = "card_name", length = 100)
    private String cardName;

    @ApiModelProperty(value = "分组ID")
    @Column(name = "group_id")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    @Column(name = "group_name", length = 100)
    private String groupName;

    @ApiModelProperty(value = "卡密类型")
    @Column(name = "card_type", nullable = false, length = 20)
    private String cardType;

    @ApiModelProperty(value = "状态")
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @ApiModelProperty(value = "到期时间")
    @Column(name = "expire_time")
    private Date expireTime;

    @ApiModelProperty(value = "最大使用次数")
    @Column(name = "max_usage")
    private Integer maxUsage = 1;

    @ApiModelProperty(value = "已使用次数")
    @Column(name = "used_count")
    private Integer usedCount = 0;

    @ApiModelProperty(value = "分配的账号ID")
    @Column(name = "assigned_account_id")
    private Long assignedAccountId;

    @ApiModelProperty(value = "分配时间")
    @Column(name = "assigned_time")
    private Date assignedTime;

    @ApiModelProperty(value = "最后使用时间")
    @Column(name = "last_used_time")
    private Date lastUsedTime;

    @ApiModelProperty(value = "有效期（小时）")
    @Column(name = "valid_hours")
    private Integer validHours;

    @ApiModelProperty(value = "是否启用")
    @Column(name = "enabled")
    private Boolean enabled = true;

    @ApiModelProperty(value = "备注")
    @Column(name = "remark", length = 500)
    private String remark;
}
