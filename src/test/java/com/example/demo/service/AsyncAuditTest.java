package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Slf4j
public class AsyncAuditTest {
    @Autowired
    private AsyncAuditService asyncAuditService;


    @Test
    public void test(){
        for(int i=0;i<5;i++){
            asyncAuditService.recordPost(1L,2L);
        }
        log.info("主线程已完成");
    }
}
