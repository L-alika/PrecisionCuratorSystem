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
package me.zhengjie.exception;

import org.springframework.util.StringUtils;

/**
 * @author Alika
 * @date 2018-11-23
 */
public class EntityExistException extends RuntimeException {

    public EntityExistException(Class clazz, String field, String val) {
        super(EntityExistException.generateMessage(clazz.getSimpleName(), field, val));
    }

    private static String generateMessage(String entity, String field, String val) {
        // 生成中文友好的错误信息
        String fieldName = getChineseFieldName(field);
        return StringUtils.capitalize(entity) + "的" + fieldName + " [" + val + "] 已存在";
    }

    /**
     * 将英文字段名转换为中文字段名
     */
    private static String getChineseFieldName(String field) {
        switch (field) {
            case "groupName":
                return "分组名称";
            case "groupCode":
                return "分组编码";
            case "account":
                return "账号";
            case "username":
                return "用户名";
            case "email":
                return "邮箱";
            case "phone":
                return "手机号";
            case "name":
                return "名称";
            case "code":
                return "编码";
            default:
                return field;
        }
    }
}
