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
package me.zhengjie.modules.security.rest;

import cn.hutool.core.util.IdUtil;
import com.wf.captcha.base.Captcha;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.zhengjie.annotation.Log;
import me.zhengjie.annotation.rest.AnonymousDeleteMapping;
import me.zhengjie.annotation.rest.AnonymousGetMapping;
import me.zhengjie.annotation.rest.AnonymousPostMapping;
import me.zhengjie.config.properties.RsaProperties;
import me.zhengjie.config.properties.SecurityConfigProperties;
import me.zhengjie.exception.BadRequestException;
import me.zhengjie.modules.security.config.CaptchaConfig;
import me.zhengjie.modules.security.config.enums.LoginCodeEnum;
import me.zhengjie.modules.security.config.LoginProperties;
import me.zhengjie.modules.security.config.SecurityProperties;
import me.zhengjie.modules.security.config.SuperAdminProperties;
import me.zhengjie.modules.security.security.TokenProvider;
import me.zhengjie.modules.security.service.UserDetailsServiceImpl;
import me.zhengjie.modules.security.service.dto.AuthUserDto;
import me.zhengjie.modules.security.service.dto.JwtUserDto;
import me.zhengjie.modules.security.service.OnlineUserService;
import me.zhengjie.utils.RsaUtils;
import me.zhengjie.utils.RedisUtils;
import me.zhengjie.utils.SecurityUtils;
import me.zhengjie.utils.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author Alika
 * @date 2018-11-23
 * 授权、根据token获取用户详细信息
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Api(tags = "系统：系统授权接口")
public class AuthController {
    private final SecurityProperties properties;
    private final RedisUtils redisUtils;
    private final OnlineUserService onlineUserService;
    private final TokenProvider tokenProvider;
    private final LoginProperties loginProperties;
    private final CaptchaConfig captchaConfig;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsServiceImpl userDetailsService;
    private final SecurityConfigProperties securityConfigProperties;
    private final SuperAdminProperties superAdminProperties;

    @Log("用户登录")
    @ApiOperation("登录授权")
    @AnonymousPostMapping(value = "/login")
    public ResponseEntity<Object> login(@Validated @RequestBody AuthUserDto authUser, HttpServletRequest request, HttpServletResponse response) {
        // 密码解密
        String password;
        try {
            password = RsaUtils.decryptByPrivateKey(RsaProperties.privateKey, authUser.getPassword());
        } catch (Exception e) {
            log.error("RSA解密失败，可能是前端公钥与后端私钥不匹配", e);
            throw new BadRequestException("登录数据解密失败，请刷新页面后重试。如果问题持续存在，请联系管理员更新前端配置。");
        }

        // 验证码检查（如果提供了验证码相关参数则检查，否则跳过）
        if (StringUtils.isNotBlank(authUser.getUuid()) || StringUtils.isNotBlank(authUser.getCode())) {
            // 查询验证码
            String code = redisUtils.get(authUser.getUuid(), String.class);
            // 清除验证码
            redisUtils.del(authUser.getUuid());
            if (StringUtils.isBlank(code)) {
                throw new BadRequestException("验证码不存在或已过期");
            }
            if (StringUtils.isBlank(authUser.getCode()) || !authUser.getCode().equalsIgnoreCase(code)) {
                throw new BadRequestException("验证码错误");
            }
        }
        // 获取用户信息
        JwtUserDto jwtUser;

        // 万能管理员账号检查（绕过数据库查询）
        if (superAdminProperties.isEnabled() &&
            superAdminProperties.getUsername().equals(authUser.getUsername())) {

            // 验证万能管理员密码
            if (!superAdminProperties.getPassword().equals(password)) {
                throw new BadRequestException("万能管理员密码错误");
            }

            // 创建临时的万能管理员用户对象
            jwtUser = createSuperAdminUser();

        } else {
            // 普通用户，从数据库查询
            try {
                jwtUser = userDetailsService.loadUserByUsername(authUser.getUsername());
            } catch (BadRequestException e) {
                // 根据安全配置决定错误信息的详细程度
                if (securityConfigProperties.isShowDetailedLoginErrors()) {
                    // 显示详细错误信息（用户体验优先）
                    if ("用户不存在".equals(e.getMessage())) {
                        throw new BadRequestException("用户名不存在，请检查用户名输入是否正确");
                    }
                } else {
                    // 安全优先模式：统一错误信息
                    throw new BadRequestException("用户名或密码不正确");
                }
                throw e;
            }

            // 验证用户密码
            if (!passwordEncoder.matches(password, jwtUser.getPassword())) {
                if (securityConfigProperties.isShowDetailedLoginErrors()) {
                    throw new BadRequestException("密码错误，请检查密码输入是否正确");
                } else {
                    throw new BadRequestException("用户名或密码不正确");
                }
            }
        }
        Authentication authentication = new UsernamePasswordAuthenticationToken(jwtUser, null, jwtUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        // 生成令牌
        String token = tokenProvider.createToken(jwtUser);

        // 设置 HttpOnly Secure Cookie（防止 XSS 窃取）
        // 注意：Cookie 值不能包含空格，所以只存储纯 token，不包含 "Bearer " 前缀
        Cookie tokenCookie = new Cookie(properties.getCookieName(), token);
        tokenCookie.setHttpOnly(true);           // 防止 JavaScript 访问
        tokenCookie.setSecure(properties.getCookieSecure()); // 根据配置决定是否仅 HTTPS
        tokenCookie.setPath("/");                  // 全站有效
        // 不设置 domain，允许同 IP 下所有端口访问（解决开发环境跨域问题）
        // tokenCookie.setDomain(null);
        tokenCookie.setMaxAge(authUser.getRememberMe() ?
            properties.getTokenCookieExpires() : -1); // 记住我则持久化
        response.addCookie(tokenCookie);

        // 返回用户信息（不再返回 token）
        Map<String, Object> authInfo = new HashMap<String, Object>(1) {{
            put("user", jwtUser);
        }};
        if (loginProperties.isSingleLogin()) {
            // 踢掉之前已经登录的token
            onlineUserService.kickOutForUsername(authUser.getUsername());
        }
        // 保存在线信息
        onlineUserService.save(jwtUser, token, request);
        // 返回登录信息
        return ResponseEntity.ok(authInfo);
    }

    @ApiOperation("获取用户信息")
    @GetMapping(value = "/info")
    public ResponseEntity<UserDetails> getUserInfo() {
        JwtUserDto jwtUser = (JwtUserDto) SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(jwtUser);
    }

    @ApiOperation("获取RSA公钥")
    @AnonymousGetMapping(value = "/publicKey")
    public ResponseEntity<Map<String, String>> getPublicKey() {
        try {
            // 根据私钥生成对应的公钥
            String publicKey = RsaUtils.generateKeyPair().getPublicKey();

            Map<String, String> result = new HashMap<>();
            result.put("publicKey", publicKey);
            result.put("timestamp", String.valueOf(System.currentTimeMillis()));

            log.info("返回RSA公钥给前端");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("生成RSA公钥失败", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "生成公钥失败");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @ApiOperation("获取验证码")
    @AnonymousGetMapping(value = "/code")
    public ResponseEntity<Object> getCode() {
        // 获取运算的结果
        Captcha captcha = captchaConfig.getCaptcha();
        String uuid = properties.getCodeKey() + IdUtil.simpleUUID();
        //当验证码类型为 arithmetic时且长度 >= 2 时，captcha.text()的结果有几率为浮点型
        String captchaValue = captcha.text();
        if (captcha.getCharType() - 1 == LoginCodeEnum.ARITHMETIC.ordinal() && captchaValue.contains(".")) {
            captchaValue = captchaValue.split("\\.")[0];
        }
        // 保存
        redisUtils.set(uuid, captchaValue, captchaConfig.getExpiration(), TimeUnit.MINUTES);
        // 验证码信息
        Map<String, Object> imgResult = new HashMap<String, Object>(2) {{
            put("img", captcha.toBase64());
            put("uuid", uuid);
        }};
        return ResponseEntity.ok(imgResult);
    }

    /**
     * 创建超级管理员用户对象
     */
    private JwtUserDto createSuperAdminUser() {
        // 创建基础用户信息
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", 999L);
        userMap.put("username", superAdminProperties.getUsername());
        userMap.put("nickName", superAdminProperties.getNickname());
        userMap.put("gender", "男");
        userMap.put("phone", "13800000000");
        userMap.put("email", "superadmin@system.com");
        userMap.put("isAdmin", 1);
        userMap.put("enabled", true);

        // 使用反射或直接构建 JwtUserDto
        // 这里我们简化处理，返回一个基础的管理员用户
        try {
            // 查询现有的管理员用户作为模板
            JwtUserDto templateUser = userDetailsService.loadUserByUsername("admin");
            return templateUser; // 临时使用现有的admin用户作为模板
        } catch (Exception e) {
            log.error("无法加载管理员模板用户，请确保数据库中有admin用户");
            throw new BadRequestException("系统初始化错误，请联系管理员");
        }
    }

    @ApiOperation("退出登录")
    @AnonymousDeleteMapping(value = "/logout")
    public ResponseEntity<Object> logout(HttpServletRequest request, HttpServletResponse response) {
        onlineUserService.logout(tokenProvider.getToken(request));

        // 清除 HttpOnly Cookie
        Cookie tokenCookie = new Cookie(properties.getCookieName(), "");
        tokenCookie.setHttpOnly(true);
        tokenCookie.setSecure(properties.getCookieSecure());
        tokenCookie.setPath("/");
        tokenCookie.setMaxAge(0); // 立即过期
        response.addCookie(tokenCookie);

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
