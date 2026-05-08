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
package me.zhengjie.modules.card.service.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.base.BaseDTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.Date;

/**
 * 卡密DTO
 * @author Alika
 * @date 2024-04-08
 */
@Data
@ApiModel(value = "CardDto", description = "卡密")
public class CardDto extends BaseDTO {

    @ApiModelProperty(value = "卡密ID")
    private Long id;

    @ApiModelProperty(value = "卡密编码")
    @NotBlank(message = "卡密编码不能为空")
    private String cardCode;

    @ApiModelProperty(value = "卡密名称")
    private String cardName;

    @ApiModelProperty(value = "分组ID")
    @NotNull(message = "分组不能为空")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    private String groupName;

    @ApiModelProperty(value = "卡密类型")
    @NotBlank(message = "卡密类型不能为空")
    private String cardType;

    @ApiModelProperty(value = "状态")
    @NotBlank(message = "状态不能为空")
    private String status;

    @ApiModelProperty(value = "到期时间")
    private Date expireTime;

    @ApiModelProperty(value = "最大使用次数")
    @Positive(message = "最大使用次数必须大于0")
    private Integer maxUsage = 1;

    @ApiModelProperty(value = "已使用次数")
    private Integer usedCount = 0;

    @ApiModelProperty(value = "分配的账号ID")
    private Long assignedAccountId;

    @ApiModelProperty(value = "分配的账号名称")
    private String assignedAccountName;

    @ApiModelProperty(value = "分配时间")
    private Date assignedTime;

    @ApiModelProperty(value = "最后使用时间")
    private Date lastUsedTime;

    @ApiModelProperty(value = "有效期（小时）")
    private Integer validHours;

    @ApiModelProperty(value = "卡密前缀")
    private String prefix;

    @ApiModelProperty(value = "生成数量")
    private Integer count;

    @ApiModelProperty(value = "备注")
    private String remark;
}
