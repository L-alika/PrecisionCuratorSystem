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
package me.zhengjie.modules.card.exception;

import lombok.extern.slf4j.Slf4j;
import me.zhengjie.exception.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 卡密模块异常处理器
 * 只处理卡密模块特定的异常，避免误抓其他模块的异常
 * @author Alika
 * @date 2025-04-10
 */
@Slf4j
@RestControllerAdvice(basePackages = "me.zhengjie.modules.card")
public class CardExceptionHandler {

    /**
     * 处理卡密相关异常
     */
    @ExceptionHandler({
        CardException.class,
        CardExpiredException.class,
        CardUsageLimitException.class,
        CardDisabledException.class
    })
    public ResponseEntity<Object> handleCardException(Exception e) {
        log.error("卡密异常: {}", e.getMessage(), e);

        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", e.getMessage());
        result.put("errorType", e.getClass().getSimpleName());

        HttpStatus status = HttpStatus.BAD_REQUEST;

        if (e instanceof CardExpiredException) {
            status = HttpStatus.GONE; // 410 Gone
        } else if (e instanceof CardUsageLimitException) {
            status = HttpStatus.TOO_MANY_REQUESTS; // 429 Too Many Requests
        } else if (e instanceof CardDisabledException) {
            status = HttpStatus.FORBIDDEN; // 403 Forbidden
        }

        return new ResponseEntity<>(result, status);
    }

    /**
     * 处理卡密模块的实体不存在异常
     * 只处理me.zhengjie.modules.card包下的异常
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Object> handleCardEntityNotFoundException(EntityNotFoundException e) {
        // 只处理卡密模块的实体不存在异常
        if (e.getClass().getName().startsWith("me.zhengjie.modules.card")) {
            log.error("卡密实体不存在: {}", e.getMessage(), e);

            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("errorType", "EntityNotFoundException");

            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        // 不是卡密模块的异常，不处理，让其他处理器处理
        throw e;
    }

    /**
     * 处理卡密模块的非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleCardIllegalArgumentException(IllegalArgumentException e) {
        // 只处理卡密模块的非法参数异常
        StackTraceElement[] stackTrace = e.getStackTrace();
        boolean isFromCardModule = false;
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().startsWith("me.zhengjie.modules.card")) {
                isFromCardModule = true;
                break;
            }
        }

        if (isFromCardModule) {
            log.error("卡密模块非法参数: {}", e.getMessage(), e);

            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("errorType", "IllegalArgumentException");

            return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
        }
        // 不是卡密模块的异常，不处理
        throw e;
    }

    /**
     * 处理卡密模块的运行时异常
     * 只处理明确来自卡密模块的异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleCardRuntimeException(RuntimeException e) {
        // 检查异常堆栈，确认是来自卡密模块
        StackTraceElement[] stackTrace = e.getStackTrace();
        boolean isFromCardModule = false;
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().startsWith("me.zhengjie.modules.card")) {
                isFromCardModule = true;
                break;
            }
        }

        if (isFromCardModule) {
            log.error("卡密模块运行时异常: {}", e.getMessage(), e);

            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "卡密系统繁忙，请稍后重试");
            result.put("errorType", "RuntimeException");

            return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        // 不是卡密模块的异常，不处理
        throw e;
    }
}
