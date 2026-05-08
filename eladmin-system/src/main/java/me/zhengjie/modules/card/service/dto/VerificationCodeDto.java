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

import java.util.Date;

/**
 * 验证码响应DTO
 * @author Alika
 * @date 2025-04-09
 */
@Data
@ApiModel(value = "VerificationCodeDto", description = "验证码响应")
public class VerificationCodeDto {

    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "获取时间")
    private Date fetchTime;

    @ApiModelProperty(value = "剩余次数")
    private Integer remainingUsage;

    @ApiModelProperty(value = "是否成功")
    private Boolean success;

    @ApiModelProperty(value = "错误信息")
    private String errorMessage;

    @ApiModelProperty(value = "分配的账号ID")
    private Long assignedAccountId;

    public static VerificationCodeDto success(String code, String phone, Integer remaining, Long accountId) {
        VerificationCodeDto dto = new VerificationCodeDto();
        dto.setSuccess(true);
        dto.setVerificationCode(code);
        dto.setPhone(phone);
        dto.setRemainingUsage(remaining);
        dto.setAssignedAccountId(accountId);
        dto.setFetchTime(new Date());
        return dto;
    }

    public static VerificationCodeDto failure(String errorMessage) {
        VerificationCodeDto dto = new VerificationCodeDto();
        dto.setSuccess(false);
        dto.setErrorMessage(errorMessage);
        return dto;
    }
}
