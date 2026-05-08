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
package me.zhengjie.modules.card.service.impl;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.modules.account.domain.Account;
import me.zhengjie.modules.account.repository.AccountRepository;
import me.zhengjie.modules.card.domain.Card;
import me.zhengjie.modules.card.repository.CardRepository;
import me.zhengjie.modules.card.service.CardVerificationService;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import me.zhengjie.modules.card.service.dto.VerificationCodeDto;
import me.zhengjie.modules.group.domain.Group;
import me.zhengjie.modules.group.repository.GroupRepository;
import me.zhengjie.modules.verification.domain.VerificationLog;
import me.zhengjie.modules.verification.repository.VerificationLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 卡密验证服务实现
 * @author Alika
 * @date 2025-04-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardVerificationServiceImpl implements CardVerificationService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final GroupRepository groupRepository;
    private final VerificationLogRepository verificationLogRepository;

    @Value("${sms.api.mock:false}")
    private Boolean mockSmsApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object verifyAndAssignAccount(CardVerifyDto cardVerifyDto) {
        // 1. 查找卡密
        Card card = cardRepository.findByCardCode(cardVerifyDto.getCardCode())
                .orElseThrow(() -> new BadRequestException("卡密不存在或已失效"));

        // 2. 检查卡密状态
        if (!card.getEnabled()) {
            throw new BadRequestException("该卡密已被禁用");
        }

        // 3. 检查使用次数
        if (card.getUsedCount() >= card.getMaxUsage()) {
            throw new BadRequestException("该卡密使用次数已达上限");
        }

        // 4. 检查是否过期
        if (card.getExpireTime() != null && card.getExpireTime().before(new Date())) {
            throw new BadRequestException("该卡密已过期");
        }

        // 5. 查找分组信息
        Group group = null;
        if (card.getGroupId() != null) {
            group = groupRepository.findById(card.getGroupId()).orElse(null);
        }

        // 6. 如果已经分配了账号，直接返回
        if (card.getAssignedAccountId() != null) {
            Account account = accountRepository.findById(card.getAssignedAccountId())
                    .orElseThrow(() -> new BadRequestException("分配的账号不存在"));

            // 检查账号状态
            if (account.getEnabled() == null || !account.getEnabled()) {
                throw new BadRequestException("分配的账号已被禁用");
            }

            return buildAccountInfo(account, card, group);
        }

        // 7. 动态分配账号
        Account account = assignAvailableAccount(group, card);

        return buildAccountInfo(account, card, group);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VerificationCodeDto getVerificationCode(String cardCode) {
        // 1. 查找卡密
        Card card = cardRepository.findByCardCode(cardCode)
                .orElseThrow(() -> new BadRequestException("卡密不存在或已失效"));

        // 2. 检查使用次数
        if (card.getUsedCount() >= card.getMaxUsage()) {
            return VerificationCodeDto.failure("该卡密使用次数已达上限");
        }

        // 3. 获取分配的账号
        if (card.getAssignedAccountId() == null) {
            return VerificationCodeDto.failure("请先验证卡密分配账号");
        }

        Account account = accountRepository.findById(card.getAssignedAccountId())
                .orElseThrow(() -> new BadRequestException("分配的账号不存在"));

        // 4. 检查账号状态
        if (account.getEnabled() == null || !account.getEnabled()) {
            return VerificationCodeDto.failure("分配的账号已被禁用");
        }

        // 5. 检查是否有API配置
        if (StrUtil.isBlank(extractApiUrl(account))) {
            return VerificationCodeDto.failure("账号未配置接码API，请在账号备注或接码平台API中配置API地址");
        }

        // 6. 获取验证码
        try {
            String verificationCode = fetchVerificationCode(account);

            // 如果验证码为空，说明还没收到，返回未到达状态
            if (StrUtil.isBlank(verificationCode)) {
                // 记录日志但不记录为失败
                recordVerificationLog(card, account, null, "验证码尚未到达", false);

                // 返回成功状态但验证码为空，前端会继续轮询
                VerificationCodeDto dto = new VerificationCodeDto();
                dto.setSuccess(true);
                dto.setVerificationCode(null);
                dto.setPhone(account.getPhone());
                dto.setRemainingUsage(card.getMaxUsage() - card.getUsedCount());
                dto.setAssignedAccountId(account.getId());
                dto.setFetchTime(new Date());
                return dto;
            }

            // 7. 记录使用日志
            recordVerificationLog(card, account, verificationCode, null, true);

            // 8. 更新使用次数
            card.setUsedCount(card.getUsedCount() + 1);
            card.setLastUsedTime(new Date());
            cardRepository.save(card);

            return VerificationCodeDto.success(
                    verificationCode,
                    account.getPhone(),
                    card.getMaxUsage() - card.getUsedCount(),
                    account.getId()
            );

        } catch (Exception e) {
            log.error("获取验证码失败", e);
            recordVerificationLog(card, account, null, e.getMessage(), false);
            return VerificationCodeDto.failure("获取验证码失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseAccount(String cardCode) {
        Card card = cardRepository.findByCardCode(cardCode)
                .orElseThrow(() -> new BadRequestException("卡密不存在"));

        if (card.getAssignedAccountId() != null) {
            // 释放账号
            Account account = accountRepository.findById(card.getAssignedAccountId())
                    .orElse(null);

            if (account != null) {
                int currentOnline = account.getCurrentOnline() != null ? account.getCurrentOnline() : 0;
                account.setCurrentOnline(Math.max(0, currentOnline - 1));
                accountRepository.save(account);
            }

            // 清除分配
            card.setAssignedAccountId(null);
            card.setAssignedTime(null);
            cardRepository.save(card);
        }
    }

    /**
     * 动态分配可用账号
     */
    private Account assignAvailableAccount(Group group, Card card) {
        Date now = new Date();
        List<Account> accounts;
        if (group != null) {
            accounts = accountRepository.findActiveAccountsByGroupId(group.getId(), "正常", now);
        } else {
            accounts = accountRepository.findActiveAccounts("正常", now);
        }

        if (accounts.isEmpty()) {
            throw new BadRequestException("暂无可用账号，请联系管理员");
        }

        Account account = accounts.stream()
                .filter(item -> Boolean.TRUE.equals(item.getEnabled()))
                .filter(item -> (item.getCurrentOnline() != null ? item.getCurrentOnline() : 0)
                        < (item.getMaxOnline() != null ? item.getMaxOnline() : 1))
                .min(Comparator.comparingInt(item -> item.getCurrentOnline() != null ? item.getCurrentOnline() : 0))
                .orElseThrow(() -> new BadRequestException("可用账号已满载，请稍后再试"));

        // 分配账号
        int currentOnline = account.getCurrentOnline() != null ? account.getCurrentOnline() : 0;
        account.setCurrentOnline(currentOnline + 1);
        accountRepository.save(account);

        // 更新卡密分配信息
        card.setAssignedAccountId(account.getId());

        // 设置分配时间（首次使用时间）
        Date assignedTime = new Date();
        card.setAssignedTime(assignedTime);

        // 计算并设置到期时间（首次使用时才开始倒计时）
        if (card.getValidHours() != null && card.getValidHours() > 0) {
            // 计算到期时间 = 分配时间 + 有效小时数
            long expireTimeMillis = assignedTime.getTime() + (card.getValidHours().longValue() * 60 * 60 * 1000);
            card.setExpireTime(new Date(expireTimeMillis));

            log.info("卡密 [{}] 首次使用，分配账号 [{}]，有效期 {} 小时，到期时间: {}",
                    card.getCardCode(),
                    account.getAccountName(),
                    card.getValidHours(),
                    new Date(expireTimeMillis));
        } else {
            log.warn("卡密 [{}] 未设置有效时长，将不会过期", card.getCardCode());
        }

        cardRepository.save(card);

        return account;
    }

    /**
     * 从接码平台获取验证码
     */
    private String fetchVerificationCode(Account account) throws Exception {
        if (Boolean.TRUE.equals(mockSmsApi)) {
            // 模拟模式：生成6位随机验证码
            return String.format("%06d", new Random().nextInt(999999));
        }

        String apiUrl = extractApiUrl(account);
        if (StrUtil.isBlank(apiUrl)) {
            throw new BadRequestException("账号备注中未配置接码API地址");
        }

        // 调用接码平台API
        return callSmsApi(apiUrl);
    }

    /**
     * 从账号配置中提取API地址。
     * 支持：
     * 1. 备注直接填写完整URL
     * 2. 备注格式：+15807828264 - https://api.smsapi.cc/api/record?token=xxx
     * 3. apiProvider字段直接填写完整URL
     */
    private String extractApiUrl(Account account) {
        String apiUrl = extractApiUrl(account.getRemark());
        if (StrUtil.isNotBlank(apiUrl)) {
            return apiUrl;
        }

        apiUrl = extractApiUrl(account.getApiProvider());
        if (StrUtil.isNotBlank(apiUrl)) {
            return apiUrl;
        }

        return null;
    }

    private String extractApiUrl(String remark) {
        if (StrUtil.isBlank(remark)) {
            return null;
        }

        Matcher matcher = Pattern.compile("https?://\\S+").matcher(remark);
        if (matcher.find()) {
            String url = matcher.group().trim();
            log.info("从账号配置中提取到API地址: {}", url);
            return url;
        }

        return null;
    }

    /**
     * 调用接码平台API获取验证码
     */
    private String callSmsApi(String apiUrl) throws Exception {
        try {
            // 创建HTTP客户端
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(apiUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000); // 10秒超时
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            log.info("调用接码API，URL: {}, 响应码: {}", apiUrl, responseCode);

            String responseBody = readResponseBody(conn, responseCode);
            log.info("接码API响应: {}", responseBody);

            String verificationCode = extractVerificationCodeFromApiResponse(responseBody);
            if (StrUtil.isNotBlank(verificationCode)) {
                log.info("提取到验证码: {}", verificationCode);
                return verificationCode;
            }

            if (responseCode != 200) {
                throw new BadRequestException("API调用失败，响应码: " + responseCode);
            }

            String errorMessage = extractApiErrorMessage(responseBody);
            if (StrUtil.isNotBlank(errorMessage) && isExplicitApiError(responseBody)) {
                throw new BadRequestException("接码平台返回错误: " + errorMessage);
            }

            log.info("验证码尚未到达或响应中未包含可识别验证码");
            return null;

        } catch (java.net.SocketTimeoutException e) {
            log.error("调用接码API超时", e);
            throw new BadRequestException("接码API响应超时，请稍后再试");
        } catch (Exception e) {
            log.error("调用接码API异常", e);
            throw new BadRequestException("调用接码API失败: " + e.getMessage());
        }
    }

    private String readResponseBody(java.net.HttpURLConnection conn, int responseCode) throws Exception {
        java.io.InputStream inputStream = responseCode >= 200 && responseCode < 400
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (inputStream == null) {
            return "";
        }
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(inputStream, "UTF-8"))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    private String extractVerificationCodeFromApiResponse(String responseBody) {
        if (StrUtil.isBlank(responseBody)) {
            return null;
        }

        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Object payload = objectMapper.readValue(responseBody, Object.class);
            return extractDataCodeOnly(payload);
        } catch (Exception e) {
            log.info("接码API响应不是标准JSON，无法从data.code读取验证码");
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private String extractDataCodeOnly(Object payload) {
        if (!(payload instanceof Map)) {
            return null;
        }

        Map<String, Object> map = (Map<String, Object>) payload;
        Object data = map.get("data");
        if (!(data instanceof Map)) {
            return null;
        }

        Object rawCode = ((Map<String, Object>) data).get("code");
        if (rawCode == null) {
            return null;
        }

        String code = String.valueOf(rawCode).trim();
        if (StrUtil.isBlank(code)) {
            return null;
        }

        return extractVerificationCode(code);
    }

    @SuppressWarnings("unchecked")
    private String extractVerificationCode(Object payload, boolean contentField) {
        if (payload == null) {
            return null;
        }

        if (payload instanceof String || payload instanceof Number) {
            String value = String.valueOf(payload);
            return contentField ? extractVerificationCode(value) : extractSixDigitVerificationCode(value);
        }

        if (payload instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) payload;

            for (String key : getVerificationCodeKeys()) {
                if (map.containsKey(key)) {
                    String code = extractVerificationCode(map.get(key), true);
                    if (StrUtil.isNotBlank(code)) {
                        return code;
                    }
                }
            }

            for (String key : getContainerKeys()) {
                if (map.containsKey(key)) {
                    String code = extractVerificationCode(map.get(key), false);
                    if (StrUtil.isNotBlank(code)) {
                        return code;
                    }
                }
            }

            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (isSkippedResponseField(entry.getKey())) {
                    continue;
                }
                String code = extractVerificationCode(entry.getValue(), false);
                if (StrUtil.isNotBlank(code)) {
                    return code;
                }
            }
        }

        if (payload instanceof Iterable) {
            for (Object item : (Iterable<?>) payload) {
                String code = extractVerificationCode(item, false);
                if (StrUtil.isNotBlank(code)) {
                    return code;
                }
            }
        }

        return null;
    }

    private String[] getVerificationCodeKeys() {
        return new String[] {
                "code", "verificationCode", "verification_code", "captcha", "sms_code",
                "smsCode", "content", "message", "msg", "sms", "record", "text"
        };
    }

    private String[] getContainerKeys() {
        return new String[] {"data", "result", "rows", "list", "records"};
    }

    private boolean isSkippedResponseField(String key) {
        if (key == null) {
            return false;
        }
        String normalized = key.toLowerCase();
        return normalized.contains("time")
                || normalized.contains("date")
                || normalized.contains("expire")
                || normalized.contains("phone")
                || normalized.contains("mobile")
                || normalized.contains("status")
                || normalized.contains("id")
                || normalized.contains("count")
                || normalized.contains("online")
                || normalized.contains("max");
    }

    private String extractApiErrorMessage(String responseBody) {
        if (StrUtil.isBlank(responseBody)) {
            return null;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> map = objectMapper.readValue(responseBody, Map.class);
            Object msg = map.get("msg");
            if (msg == null) {
                msg = map.get("message");
            }
            if (msg == null) {
                msg = map.get("error");
            }
            return msg == null ? null : String.valueOf(msg);
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean isExplicitApiError(String responseBody) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> map = objectMapper.readValue(responseBody, Map.class);
            Object code = map.get("code");
            if (code == null) {
                code = map.get("status");
            }
            if (code == null) {
                return false;
            }
            String value = String.valueOf(code);
            return !("0".equals(value) || "1".equals(value) || "200".equals(value) || "success".equalsIgnoreCase(value));
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * 记录验证码使用日志
     */
    private void recordVerificationLog(Card card, Account account, String code,
                                      String errorMessage, boolean success) {
        VerificationLog log = new VerificationLog();
        log.setCardId(card.getId());
        log.setCardCode(card.getCardCode());
        log.setAccountId(account.getId());
        log.setPhone(account.getPhone());
        log.setVerificationCode(code);
        log.setFetchTime(new Date());
        log.setSuccess(success);
        log.setErrorMessage(errorMessage);

        verificationLogRepository.save(log);
    }

    /**
     * 从完整短信中提取纯数字验证码
     * 支持多种格式：4-8位连续数字，优先6位
     */
    private String extractVerificationCode(String fullMessage) {
        if (StrUtil.isBlank(fullMessage)) {
            return null;
        }

        String code = extractSixDigitVerificationCode(fullMessage);
        if (code != null) {
            return code;
        }

        String sanitizedMessage = fullMessage
                .replaceAll("\\d{4}[-/年]\\d{1,2}[-/月]\\d{1,2}日?", " ")
                .replaceAll("\\d{1,2}:\\d{2}(:\\d{2})?", " ");

        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?<!\\d)\\d{4,8}(?!\\d)").matcher(sanitizedMessage);
        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }

    private String extractSixDigitVerificationCode(String fullMessage) {
        if (StrUtil.isBlank(fullMessage)) {
            return null;
        }

        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?<!\\d)\\d{6}(?!\\d)").matcher(fullMessage);
        if (matcher.find()) {
            return matcher.group();
        }

        return null;
    }

    /**
     * 构建账号信息响应
     */
    private Object buildAccountInfo(Account account, Card card, Group group) {
        // 如果phone字段为空，使用accountName作为手机号
        final String phoneNumber;
        if (StrUtil.isBlank(account.getPhone())) {
            phoneNumber = account.getAccountName();
        } else {
            phoneNumber = account.getPhone();
        }

        // 获取分组教程URL
        final String textTutorial = (group != null) ? group.getTextTutorial() : null;
        final String videoTutorial = (group != null) ? group.getVideoTutorial() : null;

        return new Object() {
            public final Long accountId = account.getId();
            public final String phone = phoneNumber;
            public final String accountName = account.getAccountName();
            public final Integer remainingUsage = card.getMaxUsage() - card.getUsedCount();
            public final Long assignedTime = card.getAssignedTime() != null ?
                    card.getAssignedTime().getTime() : null;
            public final String textTutorialUrl = textTutorial;
            public final String videoTutorialUrl = videoTutorial;
        };
    }
}
