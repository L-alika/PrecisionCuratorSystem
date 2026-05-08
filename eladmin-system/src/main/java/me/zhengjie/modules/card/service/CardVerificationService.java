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
package me.zhengjie.modules.card.service;

import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import me.zhengjie.modules.card.service.dto.VerificationCodeDto;

/**
 * 卡密验证服务接口
 * @author Alika
 * @date 2025-04-09
 */
public interface CardVerificationService {

    /**
     * 验证卡密并分配账号
     * @param cardVerifyDto 卡密验证信息
     * @return 分配的账号信息
     */
    Object verifyAndAssignAccount(CardVerifyDto cardVerifyDto);

    /**
     * 获取验证码
     * @param cardCode 卡密编码
     * @return 验证码信息
     */
    VerificationCodeDto getVerificationCode(String cardCode);

    /**
     * 释放账号分配
     * @param cardCode 卡密编码
     */
    void releaseAccount(String cardCode);
}
