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
package me.zhengjie.modules.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 万能管理员账号配置
 *
 * @author Alika
 * @date 2025-01-14
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "super-admin")
public class SuperAdminProperties {

    /**
     * 是否启用万能管理员账号
     */
    private boolean enabled = false;

    /**
     * 万能管理员用户名
     */
    private String username = "superadmin";

    /**
     * 万能管理员密码
     */
    private String password = "YourStrongPasswordHere123!";

    /**
     * 万能管理员昵称
     */
    private String nickname = "超级管理员";
}
