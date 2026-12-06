package com.example.demo.controller;


import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.AutoClose;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    private User newpeople;

    @Test
    void getUserSuccess() throws Exception {
        User fake =new User();


        fake.setEmail("test@email.com");
        fake.setId(1L);
        fake.setUsername("zhangsan");
        Mockito.when(userService.getUserByid(1L)).thenReturn(fake);
        mockMvc.perform(MockMvcRequestBuilders.get("/api/users/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.username").value("zhangsan"))
                .andDo(print());



    }
    // TODO 1: getUser_notFound() — 模拟 userService.getUserByid(999L) 抛出 IllegalArgumentException("用户不存在")
    //         发 GET /api/users/999，断言 $.code 等于 400 且 $.msg 等于 "用户不存在"

    // TODO 2: createUser_invalidInput() — 发 POST /api/users，传空用户名和坏邮箱 JSON
    //         不需要配 userService 剧本，直接断言 $.code 等于 400
    @BeforeEach
    void setNew(){
        newpeople=new User();
        newpeople.setUsername("lisi");
        newpeople.setEmail("lisi@email.com");
        newpeople.setId(1L);
    }
    @Test
    void getUserFaild() throws Exception {
        Mockito.when(userService.getUserByid(99L)).thenThrow(new IllegalArgumentException("用户不存在"));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/users/99"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(400))
                .andDo(print());

    }

    @Test
    void createUserInvalid() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":""}""")).andExpect(MockMvcResultMatchers.jsonPath("$.code").value(400));
    }

}
