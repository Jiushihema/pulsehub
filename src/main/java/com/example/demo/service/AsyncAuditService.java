package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class AsyncAuditService {

    @Async("pulseAsyncExecutor")
    public void recordPost(Long postId,Long userId){
        try {
            Thread.sleep(300);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
        log.info("统计日志，帖子id={}，用户id={}",postId,userId);
    }

}
