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

import cn.hutool.core.util.StrUtil;
import com.p6spy.engine.spy.appender.MessageFormattingStrategy;

import java.util.Locale;

/**
 * @author Alika
 * @description 自定义 p6spy sql输出格式
 * @date 2024-12-26
 **/
public class CustomP6SpyLogger implements MessageFormattingStrategy {

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String GRAY = "\u001B[90m";

    private static final long WARN_THRESHOLD_MS = 200L;
    private static final long SLOW_THRESHOLD_MS = 1000L;

    @Override
    public String formatMessage(int connectionId, String now, long elapsed, String category, String prepared, String sql, String url) {
        String executableSql = StrUtil.blankToDefault(sql, prepared);
        if (StrUtil.isBlank(executableSql)) {
            return "";
        }

        String normalizedSql = normalizeSql(executableSql);
        String prettySql = prettyFormatSql(normalizedSql);
        String levelTag = buildLevelTag(elapsed);
        String categoryText = StrUtil.blankToDefault(category, "statement").toUpperCase(Locale.ROOT);

        return new StringBuilder(256)
                .append(System.lineSeparator())
                .append(CYAN).append("┌─ SQL Trace ").append(levelTag).append(RESET).append(System.lineSeparator())
                .append(GRAY).append("│ time      : ").append(RESET).append(formatElapsed(elapsed)).append(System.lineSeparator())
                .append(GRAY).append("│ category  : ").append(RESET).append(categoryText).append(System.lineSeparator())
                .append(GRAY).append("│ connection: ").append(RESET).append(connectionId).append(System.lineSeparator())
                .append(GRAY).append("│ sql").append(RESET).append(System.lineSeparator())
                .append(indentSql(prettySql)).append(System.lineSeparator())
                .append(CYAN).append("└─ End SQL").append(RESET)
                .toString();
    }

    private String normalizeSql(String sql) {
        return sql
                .replaceAll("[\\t\\x0B\\f\\r ]+", " ")
                .replaceAll("\\n+", "\n")
                .trim();
    }

    private String prettyFormatSql(String sql) {
        String formatted = " " + sql + " ";
        formatted = formatted.replaceAll("(?i)\\s+(from|where|group by|order by|having|limit|values|set)\\s+", "\n$1 ");
        formatted = formatted.replaceAll("(?i)\\s+(left join|right join|inner join|outer join|join)\\s+", "\n$1 ");
        formatted = formatted.replaceAll("(?i)\\s+(and)\\s+", "\n  $1 ");
        formatted = formatted.replaceAll("(?i)\\s+(or)\\s+", "\n  $1 ");
        formatted = formatted.replaceAll("(?i)\\s*,\\s*", ",\n  ");
        return formatted.trim();
    }

    private String indentSql(String sql) {
        String[] lines = sql.split("\\n");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            builder.append(GRAY).append("│   ").append(RESET).append(lines[i].trim());
            if (i < lines.length - 1) {
                builder.append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private String buildLevelTag(long elapsed) {
        if (elapsed >= SLOW_THRESHOLD_MS) {
            return RED + "[SLOW]";
        }
        if (elapsed >= WARN_THRESHOLD_MS) {
            return YELLOW + "[WARN]";
        }
        return GREEN + "[OK]";
    }

    private String formatElapsed(long elapsed) {
        String color = elapsed >= SLOW_THRESHOLD_MS ? RED : (elapsed >= WARN_THRESHOLD_MS ? YELLOW : GREEN);
        return color + elapsed + " ms" + RESET;
    }
}
