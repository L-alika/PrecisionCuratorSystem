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
package me.zhengjie.modules.account.service.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.base.BaseDTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Date;

/**
 * 账号DTO
 * @author Alika
 * @date 2024-04-08
 */
@Data
@ApiModel(value = "AccountDto", description = "账号")
public class AccountDto extends BaseDTO {

    @ApiModelProperty(value = "账号ID")
    private Long id;

    @ApiModelProperty(value = "账号编码")
    @NotBlank(message = "账号编码不能为空")
    private String accountCode;

    @ApiModelProperty(value = "账号名称")
    @NotBlank(message = "账号名称不能为空")
    private String accountName;

    @ApiModelProperty(value = "分组ID")
    @NotNull(message = "分组不能为空")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    private String groupName;

    @ApiModelProperty(value = "账号类型")
    @NotBlank(message = "账号类型不能为空")
    private String accountType;

    @ApiModelProperty(value = "状态")
    @NotBlank(message = "状态不能为空")
    private String status;

    @ApiModelProperty(value = "到期时间")
    private Date expireTime;

    @ApiModelProperty(value = "最大在线数")
    @Positive(message = "最大在线数必须大于0")
    private Integer maxOnline = 1;

    @ApiModelProperty(value = "当前在线数")
    private Integer currentOnline = 0;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "接码平台API")
    private String apiProvider;

    @ApiModelProperty(value = "API密钥")
    private String apiKey;

    @ApiModelProperty(value = "项目ID")
    private String projectId;

    @ApiModelProperty(value = "是否启用")
    private Boolean enabled = true;

    @ApiModelProperty(value = "备注")
    private String remark;
}
