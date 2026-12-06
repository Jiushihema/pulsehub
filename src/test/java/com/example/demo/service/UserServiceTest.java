package com.example.demo.service;

import com.example.demo.mapper.UserMapper;
import com.example.demo.model.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private UserService userService;
    private User fakeNew;
    @BeforeEach
    void setData(){
        fakeNew=new User();
        fakeNew.setUsername("wangwu");
        fakeNew.setEmail("test@email.com");
        fakeNew.setId(4L);
    }

    @Test
    void getUserByID() throws Exception{
        Mockito.when(userMapper.selectById(4L)).thenReturn(fakeNew);

        Assertions.assertNotNull(userService.getUserByid(4L));

        Assertions.assertEquals("wangwu",userService.getUserByid(4L).getUsername());


    }
    @Test
    void getUserByidNotefound() throws Exception{
        Mockito.when(userMapper.selectById(4L)).thenReturn(null);


        IllegalArgumentException e=Assertions.assertThrows(IllegalArgumentException.class,()->userService.getUserByid(4L));

        Assertions.assertEquals("用户不存在",e.getMessage());
    }
}