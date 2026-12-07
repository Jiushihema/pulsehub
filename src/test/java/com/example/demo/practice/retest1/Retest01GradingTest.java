package com.example.demo.practice.retest1;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventSignupController.class)
class Retest01GradingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventSignupService eventSignupService;

    @Test
    @DisplayName("1. 校验 Controller 类注解、构造器注入与 @Slf4j")
    void test1_controllerUsesConstructorInjectionAndSlf4j() {
        Class<?> clazz = EventSignupController.class;

        assertTrue(clazz.isAnnotationPresent(RestController.class),
                "EventSignupController 缺少 @RestController 注解");

        boolean hasServiceConstructor = false;
        for (Constructor<?> ctor : clazz.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].equals(EventSignupService.class)) {
                hasServiceConstructor = true;
                break;
            }
        }
        assertTrue(hasServiceConstructor,
                "请通过单参构造器（或 @RequiredArgsConstructor）注入 EventSignupService");

        boolean hasFinalServiceField = false;
        boolean hasLoggerField = false;
        for (Field field : clazz.getDeclaredFields()) {
            assertFalse(field.isAnnotationPresent(Autowired.class),
                    "禁止使用字段 @Autowired，请改为构造器注入（字段: " + field.getName() + "）");
            if (field.getType().equals(EventSignupService.class) && Modifier.isFinal(field.getModifiers())) {
                hasFinalServiceField = true;
            }
            if (field.getType().equals(Logger.class)) {
                hasLoggerField = true;
            }
        }

        assertTrue(hasFinalServiceField, "EventSignupService 依赖字段应声明为 private final");
        assertTrue(hasLoggerField, "EventSignupController 缺少 @Slf4j 日志注解");
    }

    @Test
    @DisplayName("2. 校验正常报名 POST /api/events/10/signups 与 JSON 入参绑定")
    void test2_signupSuccess() throws Exception {
        SignupRecord saved = new SignupRecord(
                1001L,
                10L,
                "alice",
                "alice@pulsehub.dev",
                2,
                new BigDecimal("19.90"),
                "CONFIRMED"
        );
        when(eventSignupService.register(eq(10L), any(SignupRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/events/{eventId}/signups", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "alice",
                                  "contactEmail": "alice@pulsehub.dev",
                                  "seats": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1001))
                .andExpect(jsonPath("$.data.nickname").value("alice"));

        ArgumentCaptor<SignupRequest> captor = ArgumentCaptor.forClass(SignupRequest.class);
        verify(eventSignupService).register(eq(10L), captor.capture());

        SignupRequest captured = captor.getValue();
        assertNotNull(captured, "传入 Service 的请求体对象不能为 null");
        assertEquals("alice", captured.getNickname(), "nickname 未正确解析，请检查是否漏了 @RequestBody");
        assertEquals("alice@pulsehub.dev", captured.getContactEmail(), "contactEmail 未正确解析，请检查是否漏了 @RequestBody");
        assertEquals(2, captured.getSeats(), "seats 未正确解析，请检查是否漏了 @RequestBody");
    }

    @Test
    @DisplayName("3. 校验 contactEmail 为 null 时触发拦截返回 code=400")
    void test3_rejectNullEmail() throws Exception {
        mockMvc.perform(post("/api/events/{eventId}/signups", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "alice",
                                  "contactEmail": null,
                                  "seats": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(eventSignupService);
    }

    @Test
    @DisplayName("4. 校验空白 nickname 与非法 seats 被拦截返回 code=400")
    void test4_rejectBlankNicknameAndInvalidSeats() throws Exception {
        mockMvc.perform(post("/api/events/{eventId}/signups", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "   ",
                                  "contactEmail": "alice@pulsehub.dev",
                                  "seats": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/events/{eventId}/signups", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "alice",
                                  "contactEmail": "alice@pulsehub.dev",
                                  "seats": 0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verifyNoInteractions(eventSignupService);
    }

    @Test
    @DisplayName("5. 校验 Service 抛出 IllegalArgumentException 时由全局异常处理器返回 code=400")
    void test5_businessExceptionHandledByGlobalHandler() throws Exception {
        when(eventSignupService.register(eq(99L), any(SignupRequest.class)))
                .thenThrow(new IllegalArgumentException("活动名额已满"));

        mockMvc.perform(post("/api/events/{eventId}/signups", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "bob",
                                  "contactEmail": "bob@pulsehub.dev",
                                  "seats": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("活动名额已满"));
    }

    @Test
    @DisplayName("6. 校验 sumRevenueByEvent 分组累加与空值/状态过滤")
    void test6_sumRevenueByEvent() {
        EventSignupService service = new EventSignupService();

        Map<Long, BigDecimal> emptyMap = service.sumRevenueByEvent(null);
        assertNotNull(emptyMap, "传入 null 时应返回空 Map，不能返回 null");
        assertTrue(emptyMap.isEmpty(), "传入 null 时应返回空 Map");

        List<SignupRecord> records = Arrays.asList(
                null,
                new SignupRecord(1L, 10L, "a", "a@pulsehub.dev", 2, new BigDecimal("19.90"), "CONFIRMED"),
                new SignupRecord(2L, 10L, "b", "b@pulsehub.dev", 3, new BigDecimal("19.90"), "CONFIRMED"),
                new SignupRecord(3L, 10L, "c", "c@pulsehub.dev", 2, new BigDecimal("19.90"), "CANCELLED"),
                new SignupRecord(4L, 10L, "d", "d@pulsehub.dev", 2, new BigDecimal("19.90"), null),
                new SignupRecord(5L, 10L, "e", "e@pulsehub.dev", 0, new BigDecimal("19.90"), "CONFIRMED"),
                new SignupRecord(6L, 10L, "f", "f@pulsehub.dev", 2, null, "CONFIRMED"),
                new SignupRecord(7L, null, "g", "g@pulsehub.dev", 2, new BigDecimal("19.90"), "CONFIRMED"),
                new SignupRecord(8L, 20L, "h", "h@pulsehub.dev", 1, new BigDecimal("50.00"), "CONFIRMED")
        );

        Map<Long, BigDecimal> result = service.sumRevenueByEvent(records);
        assertNotNull(result, "汇总结果 Map 不能为 null");
        assertEquals(2, result.size(), "有效已确认活动应恰好有 2 个（10 和 20）");

        assertNotNull(result.get(10L), "活动 10 统计缺失，请检查是否漏了 put 写回 Map");
        assertEquals(0, new BigDecimal("99.50").compareTo(result.get(10L)),
                "活动 10 总收入应为 99.50，实际为: " + result.get(10L));

        assertNotNull(result.get(20L), "活动 20 统计缺失");
        assertEquals(0, new BigDecimal("50.00").compareTo(result.get(20L)),
                "活动 20 总收入应为 50.00，实际为: " + result.get(20L));
    }
}
