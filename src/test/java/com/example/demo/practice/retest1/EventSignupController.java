package com.example.demo.practice.retest1;

import com.example.demo.common.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 活动报名接口控制器。
 * <p>
 * TODO 3：按以下规格补全整个 Controller（禁用 AI 整段生成）：
 * 1. 类注解：加上日志注解、REST 控制器注解，以及统一路径前缀 "/api/events"；
 * 2. 依赖注入：声明 private final EventSignupService eventSignupService，通过构造器注入（禁止手动 new，禁止字段 @Autowired）；
 * 3. 接口方法：
 *    - 映射路径：POST /api/events/{eventId}/signups
 *    - 参数：路径变量 Long eventId + 经过参数校验的 JSON 请求体 SignupRequest req
 *    - 逻辑：调用 eventSignupService.register(eventId, req)，使用 SLF4J {} 占位符记录 1 行 INFO 日志（包含 eventId 与新记录 id），最后用 Result.success(...) 返回。
 */
@RestController
@RequestMapping("/api/events")
@Slf4j
public class EventSignupController {
    private final EventSignupService eventSignupService;


    public EventSignupController(EventSignupService eventSignupService) {
        this.eventSignupService = eventSignupService;
    }
    @PostMapping("/{eventId}/signups")
    public Result<SignupRecord> Reg(@PathVariable Long eventId, @Valid @RequestBody SignupRequest req){
        SignupRecord register = eventSignupService.register(eventId, req);
        log.info("新的事件id是： {}，新的记录id是：{}",register.getEventId(),register.getId());
        return Result.success(register);
    }
}
