package me.zhengjie.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 测试Bug配置类
 * 用于压力测试和学习时间相关的系统问题
 * 警告：生产环境必须将 enabled 设置为 false
 *
 * @author Claude Code
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "test-bug")
public class TestBugConfig {

    /**
     * 全局开关，控制所有测试Bug是否启用
     */
    private boolean enabled = false;

    /**
     * 内存泄漏测试配置
     */
    private MemoryLeak memoryLeak = new MemoryLeak();

    /**
     * 线程泄漏配置
     */
    private ThreadLeak threadLeak = new ThreadLeak();

    /**
     * CPU泄漏测试配置
     */
    private CpuLeak cpuLeak = new CpuLeak();

    /**
     * 是否允许清理API无需认证（仅测试环境）
     */
    private boolean allowCleanupWithoutAuth = false;

    @Data
    public static class MemoryLeak {
        /**
         * 是否启用内存泄漏测试
         */
        private boolean enabled = false;

        /**
         * 每次请求添加的数据量（KB）
         */
        private int dataSizeKb = 10;
    }

    @Data
    public static class ThreadLeak {
        /**
         * 是否启用线程泄漏
         */
        private boolean enabled = false;

        /**
         * 每次创建的线程数
         */
        private int threadsPerRequest = 1;
    }

    @Data
    public static class CpuLeak {
        /**
         * 是否启用CPU泄漏测试
         */
        private boolean enabled = false;

        /**
         * 后台死循环线程数
         */
        private int threadCount = 2;
    }

    /**
     * 检查指定的bug是否启用（需要全局开关和具体bug开关都为true）
     */
    public boolean isBugEnabled(String bugType) {
        if (!enabled) {
            return false;
        }

        switch (bugType.toLowerCase()) {
            case "memory-leak":
                return memoryLeak.isEnabled();
            case "thread-leak":
                return threadLeak.isEnabled();
            case "cpu-leak":
                return cpuLeak.isEnabled();
            default:
                return false;
        }
    }
}
