package me.zhengjie.service;

import lombok.extern.slf4j.Slf4j;
import me.zhengjie.config.TestBugConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 测试Bug服务类
 * 用于压力测试和学习时间相关的系统问题
 * 警告：仅用于测试环境，生产环境必须禁用
 *
 * @author Claude Code
 */
@Slf4j
@Service
public class TestBugService {

    @Autowired
    private TestBugConfig testBugConfig;

    /**
     * 用于内存泄漏的无限增长缓存
     */
    private static final Map<String, byte[]> MEMORY_LEAK_CACHE = new ConcurrentHashMap<>();

    /**
     * 用于线程泄漏的线程列表
     */
    private static final List<Thread> LEAKED_THREADS = new ArrayList<>();

    /**
     * CPU泄漏测试的线程列表
     */
    private static final List<Thread> CPU_LEAK_THREADS = new ArrayList<>();

    /**
     * 是否已初始化CPU泄漏线程
     */
    private volatile boolean cpuLeakInitialized = false;

    /**
     * 初始化方法，如果启用了CPU泄漏测试，则启动CPU泄漏线程
     */
    @PostConstruct
    public void init() {
        if (testBugConfig.isBugEnabled("cpu-leak")) {
            log.warn("⚠️ 测试Bug已启用：CPU泄漏测试 - 仅用于压力测试环境");
            startCpuLeakThreads();
        }
    }

    /**
     * 销毁方法，清理资源
     */
    @PreDestroy
    public void destroy() {
        log.info("清理测试Bug资源...");

        // 关闭CPU泄漏线程
        for (Thread thread : CPU_LEAK_THREADS) {
            thread.interrupt();
        }

        // 关闭线程泄漏的线程
        for (Thread thread : LEAKED_THREADS) {
            thread.interrupt();
        }

        // 清空缓存
        MEMORY_LEAK_CACHE.clear();
        LEAKED_THREADS.clear();
        CPU_LEAK_THREADS.clear();
    }

    /**
     * 内存泄漏：每次调用都向缓存添加大量数据
     */
    public void triggerMemoryLeak() {
        if (!testBugConfig.isBugEnabled("memory-leak")) {
            return;
        }

        // 安全限制：超过10万条后停止，避免测试环境完全崩溃
//        if (MEMORY_LEAK_CACHE.size() > 100000) {
//            log.error("🚨 内存泄漏已达安全上限（100000条），已自动停止。请手动清理或重启应用。");
//            return;
//        }

        try {
            int dataSize = testBugConfig.getMemoryLeak().getDataSizeKb() * 1024;
            byte[] data = new byte[dataSize];
            String key = "memory_leak_" + System.currentTimeMillis();

            MEMORY_LEAK_CACHE.put(key, data);

            if (MEMORY_LEAK_CACHE.size() % 10 == 0) {
                log.warn("⚠️ 内存泄漏：缓存条目数 = {}, 占用内存约 = {} MB",
                        MEMORY_LEAK_CACHE.size(),
                        (MEMORY_LEAK_CACHE.size() * testBugConfig.getMemoryLeak().getDataSizeKb()) / 1024);
            }

            // 接近上限时警告
            if (MEMORY_LEAK_CACHE.size() > 80000) {
                log.error("🚨 内存泄漏即将达到上限（{}/100000），建议立即停止测试！", MEMORY_LEAK_CACHE.size());
            }
        } catch (OutOfMemoryError e) {
            log.error("🚨 内存不足！内存泄漏已导致OOM。", e);
            throw e;
        } catch (Exception e) {
            log.error("内存泄漏出错", e);
        }
    }

    /**
     * 线程泄漏：创建不关闭的线程
     */
    public void triggerThreadLeak() {
        if (!testBugConfig.isBugEnabled("thread-leak")) {
            return;
        }

        // 安全限制：超过100个线程后停止
        if (LEAKED_THREADS.size() >= 100) {
            log.error("🚨 线程泄漏已达安全上限（100个），已自动停止。系统线程数过多！");
            return;
        }

        int threadCount = testBugConfig.getThreadLeak().getThreadsPerRequest();

        for (int i = 0; i < threadCount; i++) {
            Thread thread = new Thread(() -> {
                try {
                    // 线程永不退出
                    while (!Thread.currentThread().isInterrupted()) {
                        Thread.sleep(1000);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "LeakedThread-" + System.currentTimeMillis());

            thread.setDaemon(false);
            thread.start();
            LEAKED_THREADS.add(thread);
        }

        if (LEAKED_THREADS.size() % 5 == 0) {
            log.warn("⚠️ 线程泄漏：已泄漏线程数 = {}", LEAKED_THREADS.size());
        }

        // 接近上限时警告
        if (LEAKED_THREADS.size() > 80) {
            log.error("🚨 线程泄漏即将达到上限（{}/100），系统线程数过多！", LEAKED_THREADS.size());
        }
    }

    /**
     * 启动CPU泄漏线程（死循环）
     */
    private synchronized void startCpuLeakThreads() {
        if (cpuLeakInitialized) {
            return;
        }

        int threadCount = testBugConfig.getCpuLeak().getThreadCount();

        for (int i = 0; i < threadCount; i++) {
            Thread thread = new Thread(() -> {
                log.info("CPU泄漏测试线程启动");
                long counter = 0;
                while (!Thread.currentThread().isInterrupted()) {
                    // 死循环，消耗CPU
                    counter++;
                    if (counter % 100000000 == 0) {
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
                log.info("CPU泄漏测试线程停止");
            }, "CpuLeakThread-" + i);

            thread.setDaemon(false);
            thread.start();
            CPU_LEAK_THREADS.add(thread);
        }

        cpuLeakInitialized = true;
        log.warn("⚠️ CPU泄漏测试已启动，死循环线程数 = {}", threadCount);
    }

    /**
     * 获取当前内存泄漏缓存的统计信息
     */
    public Map<String, Object> getMemoryLeakStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cacheSize", MEMORY_LEAK_CACHE.size());
        long totalMemoryMB = (MEMORY_LEAK_CACHE.size() * testBugConfig.getMemoryLeak().getDataSizeKb()) / 1024;
        stats.put("estimatedMemoryMB", totalMemoryMB);
        return stats;
    }

    /**
     * 获取线程泄漏的统计信息
     */
    public Map<String, Object> getThreadLeakStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("leakedThreads", LEAKED_THREADS.size());
        int aliveCount = 0;
        for (Thread thread : LEAKED_THREADS) {
            if (thread.isAlive()) {
                aliveCount++;
            }
        }
        stats.put("aliveThreads", aliveCount);
        return stats;
    }

    /**
     * 获取所有测试Bug的统计信息
     */
    public Map<String, Object> getAllBugStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("testBugEnabled", testBugConfig.isEnabled());
        stats.put("memoryLeak", getMemoryLeakStats());
        stats.put("threadLeak", getThreadLeakStats());
        stats.put("cpuLeakThreads", CPU_LEAK_THREADS.size());
        return stats;
    }

    /**
     * 清理所有测试数据（不重启应用的情况下释放资源）
     */
    public synchronized void cleanupTestData() {
        log.info("开始清理测试Bug数据...");

        // 清理内存泄漏缓存
        int memoryCount = MEMORY_LEAK_CACHE.size();
        MEMORY_LEAK_CACHE.clear();
        log.info("清理内存泄漏缓存：{} 条", memoryCount);

        // 中断泄漏的线程
        int interruptedThreads = 0;
        for (Thread thread : LEAKED_THREADS) {
            if (thread.isAlive()) {
                thread.interrupt();
                interruptedThreads++;
            }
        }
        LEAKED_THREADS.clear();
        log.info("中断泄漏的线程：{} 个", interruptedThreads);

        // 中断CPU泄漏线程
        interruptedThreads = 0;
        for (Thread thread : CPU_LEAK_THREADS) {
            if (thread.isAlive()) {
                thread.interrupt();
                interruptedThreads++;
            }
        }
        CPU_LEAK_THREADS.clear();
        cpuLeakInitialized = false;
        log.info("中断CPU泄漏线程：{} 个", interruptedThreads);

        // 建议JVM执行GC
        System.gc();
        log.info("测试Bug数据清理完成，已建议JVM执行GC");
    }
}
