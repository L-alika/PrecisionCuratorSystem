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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

/**
 * 卡密验证DTO
 * @author Alika
 * @date 2025-04-09
 */
@Data
@ApiModel(value = "CardVerifyDto", description = "卡密验证")
public class CardVerifyDto {

    @ApiModelProperty(value = "卡密编码", required = true)
    @NotBlank(message = "卡密编码不能为空")
    private String cardCode;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;
}
