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
package me.zhengjie.modules.verification.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import me.zhengjie.base.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 验证码使用记录实体类
 * @author Alika
 * @date 2025-04-09
 */
@Entity
@Getter
@Setter
@Table(name = "sys_verification_log")
@ApiModel(value = "VerificationLog", description = "验证码使用记录")
public class VerificationLog extends BaseEntity {

    @ApiModelProperty(value = "记录ID")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long id;

    @ApiModelProperty(value = "卡密ID")
    @Column(name = "card_id")
    private Long cardId;

    @ApiModelProperty(value = "卡密编码")
    @Column(name = "card_code", length = 50)
    private String cardCode;

    @ApiModelProperty(value = "账号ID")
    @Column(name = "account_id")
    private Long accountId;

    @ApiModelProperty(value = "手机号")
    @Column(name = "phone", length = 20)
    private String phone;

    @ApiModelProperty(value = "验证码")
    @Column(name = "verification_code", length = 20)
    private String verificationCode;

    @ApiModelProperty(value = "获取时间")
    @Column(name = "fetch_time")
    private Date fetchTime;

    @ApiModelProperty(value = "是否成功")
    @Column(name = "success")
    private Boolean success;

    @ApiModelProperty(value = "错误信息")
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @ApiModelProperty(value = "IP地址")
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @ApiModelProperty(value = "用户代理")
    @Column(name = "user_agent", length = 500)
    private String userAgent;
}
