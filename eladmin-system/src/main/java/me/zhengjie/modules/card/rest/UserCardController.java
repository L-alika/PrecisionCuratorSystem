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
package me.zhengjie.modules.card.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.rest.AnonymousGetMapping;
import me.zhengjie.annotation.rest.AnonymousPostMapping;
import me.zhengjie.modules.card.service.CardVerificationService;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import me.zhengjie.modules.card.service.dto.VerificationCodeDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端卡密验证Controller
 * @author Alika
 * @date 2025-04-09
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "用户端：卡密验证")
@RequestMapping("/api/user/card")
public class UserCardController {

    private final CardVerificationService cardVerificationService;

    @AnonymousPostMapping
    @ApiOperation("验证卡密并分配账号")
    public ResponseEntity<Object> verifyAndAssign(@Validated @RequestBody CardVerifyDto cardVerifyDto) {
        try {
            Object result = cardVerificationService.verifyAndAssignAccount(cardVerifyDto);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(formatErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @AnonymousGetMapping("/verification-code")
    @ApiOperation("获取验证码")
    public ResponseEntity<VerificationCodeDto> getVerificationCode(@RequestParam String cardCode) {
        try {
            VerificationCodeDto result = cardVerificationService.getVerificationCode(cardCode);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            VerificationCodeDto errorDto = VerificationCodeDto.failure(e.getMessage());
            return new ResponseEntity<>(errorDto, HttpStatus.OK);
        }
    }

    @AnonymousPostMapping("/release")
    @ApiOperation("释放账号分配")
    public ResponseEntity<Object> releaseAccount(@RequestParam String cardCode) {
        try {
            cardVerificationService.releaseAccount(cardCode);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(formatErrorResponse(e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * 构建错误响应
     */
    private Object formatErrorResponse(String message) {
        return new Object() {
            public final String error = message;
            public final Boolean success = false;
        };
    }
}
