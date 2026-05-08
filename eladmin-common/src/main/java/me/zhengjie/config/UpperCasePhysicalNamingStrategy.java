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
package me.zhengjie.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

import java.util.Locale;

/**
 * @author Alika
 * @description 达梦数据库命名策略，将驼峰命名转换为大写下划线命名
 * 例如: createTime → CREATE_TIME, userId → USER_ID
 * @date 2024-12-26
 **/
public class UpperCasePhysicalNamingStrategy implements PhysicalNamingStrategy {

    @Override
    public Identifier toPhysicalCatalogName(Identifier identifier, JdbcEnvironment context) {
        return identifier;
    }

    @Override
    public Identifier toPhysicalSchemaName(Identifier identifier, JdbcEnvironment context) {
        return identifier;
    }

    @Override
    public Identifier toPhysicalSequenceName(Identifier identifier, JdbcEnvironment context) {
        return convertToUpperCaseWithUnderscores(identifier);
    }

    @Override
    public Identifier toPhysicalTableName(Identifier identifier, JdbcEnvironment context) {
        return convertToUpperCaseWithUnderscores(identifier);
    }

    @Override
    public Identifier toPhysicalColumnName(Identifier identifier, JdbcEnvironment context) {
        return convertToUpperCaseWithUnderscores(identifier);
    }

    private Identifier convertToUpperCaseWithUnderscores(final Identifier identifier) {
        if (identifier == null) {
            return null;
        }

        final String name = identifier.getText();
        // 转换为大写下划线命名 (CREATE_TIME)
        final String convertedName = addUnderscores(name).toUpperCase(Locale.ENGLISH);

        return !convertedName.equals(name)
            ? Identifier.toIdentifier(convertedName, identifier.isQuoted())
            : identifier;
    }

    /**
     * 将驼峰命名转换为下划线命名
     * 例如: createTime → create_time, userId → user_id
     */
    private String addUnderscores(String name) {
        final StringBuilder buf = new StringBuilder(name.replace('.', '_'));
        for (int i = 1; i < buf.length() - 1; i++) {
            if (
                Character.isLowerCase(buf.charAt(i - 1)) &&
                Character.isUpperCase(buf.charAt(i)) &&
                Character.isLowerCase(buf.charAt(i + 1))
            ) {
                buf.insert(i++, '_');
            }
        }
        return buf.toString();
    }
}
