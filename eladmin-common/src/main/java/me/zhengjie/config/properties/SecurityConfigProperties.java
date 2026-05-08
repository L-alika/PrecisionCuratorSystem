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
package me.zhengjie.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 安全配置属性
 * @author Alika
 * @date 2025-04-11
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.config")
public class SecurityConfigProperties {

    /**
     * 是否显示详细的登录错误信息
     * true: 区分"用户不存在"和"密码错误"（用户体验优先）
     * false: 统一提示"用户名或密码不正确"（安全性优先）
     */
    private boolean showDetailedLoginErrors = false;

    /**
     * 登录失败时的重定向页面
     */
    private String loginFailureUrl = "/login";

    /**
     * 是否记录登录失败尝试
     */
    private boolean logLoginFailures = true;

    /**
     * 最大登录失败次数（-1表示不限制）
     */
    private int maxLoginAttempts = -1;
}
