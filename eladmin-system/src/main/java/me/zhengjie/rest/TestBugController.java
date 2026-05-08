package me.zhengjie.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.rest.AnonymousPostMapping;
import me.zhengjie.config.TestBugConfig;
import me.zhengjie.service.TestBugService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试Bug控制器
 * 用于压力测试和学习时间相关的系统问题
 * 仅在测试环境使用，生产环境必须禁用
 *
 * @author Claude Code
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "测试Bug管理：仅用于压力测试和学习")
@RequestMapping("/api/test-bug")
public class TestBugController {

    private final TestBugService testBugService;
    private final TestBugConfig testBugConfig;

    @ApiOperation("触发内存泄漏测试")
    @PostMapping("/memory-leak")
    @PreAuthorize("@el.check('test-bug:trigger')")
    public ResponseEntity<Object> triggerMemoryLeak() {
        testBugService.triggerMemoryLeak();
        Map<String, Object> result = new HashMap<>();
        result.put("message", "内存泄漏测试已触发");
        result.put("stats", testBugService.getMemoryLeakStats());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @ApiOperation("触发线程泄漏")
    @PostMapping("/thread-leak")
    @PreAuthorize("@el.check('test-bug:trigger')")
    public ResponseEntity<Object> triggerThreadLeak() {
        testBugService.triggerThreadLeak();
        Map<String, Object> result = new HashMap<>();
        result.put("message", "线程泄漏已触发");
        result.put("stats", testBugService.getThreadLeakStats());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @ApiOperation("获取所有测试Bug的统计信息")
    @GetMapping("/stats")
    @PreAuthorize("@el.check('test-bug:view')")
    public ResponseEntity<Object> getBugStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "获取统计信息成功");
        result.put("data", testBugService.getAllBugStats());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @ApiOperation("清理所有测试Bug产生的数据（测试环境可无需认证）")
    @AnonymousPostMapping("/cleanup")
    public ResponseEntity<Object> cleanup() {
        // 检查是否允许无需认证清理
        if (!testBugConfig.isAllowCleanupWithoutAuth()) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "此接口需要认证，请提供有效的token");
            error.put("requireAuth", true);
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }

        testBugService.cleanupTestData();
        Map<String, Object> result = new HashMap<>();
        result.put("message", "测试数据清理完成");
        result.put("stats", testBugService.getAllBugStats());
        result.put("requireAuth", false);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @ApiOperation("批量触发所有启用的测试Bug")
    @PostMapping("/trigger-all")
    @PreAuthorize("@el.check('test-bug:trigger')")
    public ResponseEntity<Object> triggerAllBugs(@RequestParam(defaultValue = "1") int times) {
        Map<String, Object> result = new HashMap<>();

        for (int i = 0; i < times; i++) {
            testBugService.triggerMemoryLeak();
            testBugService.triggerThreadLeak();
        }

        result.put("message", "已批量触发测试Bug " + times + " 次");
        result.put("stats", testBugService.getAllBugStats());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @ApiOperation("触发组合测试（模拟真实场景）")
    @PostMapping("/combination-test")
    @PreAuthorize("@el.check('test-bug:trigger')")
    public ResponseEntity<Object> combinationTest(@RequestParam(defaultValue = "100") int requestCount) {
        Map<String, Object> result = new HashMap<>();

        // 模拟多个请求，每个请求都可能触发不同的bug
        for (int i = 0; i < requestCount; i++) {
            // 20%的概率触发内存泄漏
            if (Math.random() < 0.2) {
                testBugService.triggerMemoryLeak();
            }

            // 5%的概率触发线程泄漏
            if (Math.random() < 0.05) {
                testBugService.triggerThreadLeak();
            }
        }

        result.put("message", "组合测试完成，模拟了 " + requestCount + " 个请求");
        result.put("stats", testBugService.getAllBugStats());
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
