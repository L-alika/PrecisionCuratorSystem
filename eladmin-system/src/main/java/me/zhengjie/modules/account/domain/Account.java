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
package me.zhengjie.modules.account.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import me.zhengjie.base.BaseEntity;
import me.zhengjie.modules.account.service.dto.AccountDto;

import javax.persistence.*;
import java.util.Date;

/**
 * 账号实体类
 * @author Alika
 * @date 2024-04-08
 */
@Entity
@Getter
@Setter
@Table(name = "sys_account")
@ApiModel(value = "Account", description = "账号")
public class Account extends BaseEntity {

    @ApiModelProperty(value = "账号ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long id;

    @ApiModelProperty(value = "账号编码")
    @Column(name = "account_code", unique = true, nullable = false, length = 50)
    private String accountCode;

    @ApiModelProperty(value = "账号名称")
    @Column(name = "account_name", nullable = false, length = 100)
    private String accountName;

    @ApiModelProperty(value = "分组ID")
    @Column(name = "group_id")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    @Column(name = "group_name", length = 100)
    private String groupName;

    @ApiModelProperty(value = "账号类型")
    @Column(name = "account_type", nullable = false, length = 20)
    private String accountType;

    @ApiModelProperty(value = "状态")
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @ApiModelProperty(value = "到期时间")
    @Column(name = "expire_time")
    private Date expireTime;

    @ApiModelProperty(value = "最大在线数")
    @Column(name = "max_online")
    private Integer maxOnline = 1;

    @ApiModelProperty(value = "当前在线数")
    @Column(name = "current_online")
    private Integer currentOnline = 0;

    @ApiModelProperty(value = "手机号")
    @Column(name = "phone", length = 20)
    private String phone;

    @ApiModelProperty(value = "接码平台API")
    @Column(name = "api_provider", length = 50)
    private String apiProvider;

    @ApiModelProperty(value = "API密钥")
    @Column(name = "api_key", length = 200)
    private String apiKey;

    @ApiModelProperty(value = "项目ID")
    @Column(name = "project_id", length = 100)
    private String projectId;

    @ApiModelProperty(value = "是否启用")
    @Column(name = "enabled")
    private Boolean enabled = true;

    @ApiModelProperty(value = "备注")
    @Column(name = "remark", length = 500)
    private String remark;
}
