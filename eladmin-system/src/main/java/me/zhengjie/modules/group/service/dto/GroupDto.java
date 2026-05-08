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
package me.zhengjie.modules.group.service.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.base.BaseDTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 分组DTO
 * @author Alika
 * @date 2024-04-08
 */
@Data
@ApiModel(value = "GroupDto", description = "分组")
public class GroupDto extends BaseDTO {

    @ApiModelProperty(value = "分组ID")
    private Long id;

    @ApiModelProperty(value = "分组编码")
    @NotBlank(message = "分组编码不能为空")
    private String groupCode;

    @ApiModelProperty(value = "分组名称")
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

    @ApiModelProperty(value = "默认时长（小时）")
    @NotNull(message = "默认时长不能为空")
    @Positive(message = "默认时长必须大于0")
    private Double defaultDuration;

    @ApiModelProperty(value = "图文教程URL")
    private String textTutorial;

    @ApiModelProperty(value = "视频教程URL")
    private String videoTutorial;

    @ApiModelProperty(value = "账号数量")
    private Integer accountCount = 0;

    @ApiModelProperty(value = "卡密数量")
    private Integer cardCount = 0;

    @ApiModelProperty(value = "使用中卡密数量")
    private Integer usedCardCount = 0;

    @ApiModelProperty(value = "备注")
    private String remark;
}
