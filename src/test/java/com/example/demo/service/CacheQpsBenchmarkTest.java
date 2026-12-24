package com.example.demo.service;

import com.example.demo.mapper.PostMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testng.reporters.AbstractXmlReporter;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@SpringBootTest
public class CacheQpsBenchmarkTest {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostService postService;

    @Test
    public void qpsWithCacheTest() throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end= new CountDownLatch(32);
        ThreadPoolExecutor executor = new ThreadPoolExecutor(32, 64, 1000L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1000));
        for(int j=0;j<32;j++){
            executor.submit(
                    ()->{
                        try {
                            start.await();
                            for(int i=0;i<100;i++){
                                postService.getPostById(1000121L);
                                //postMapper.selectById(1000121L);
                            }

                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }finally {
                            end.countDown();
                        }

                    }
            );
        }
        for (int k = 0; k < 20; k++) {
            postService.getPostById(1000121L);
        }
        start.countDown();
        long startTime = System.nanoTime();
        end.await();
        long endTime = System.nanoTime();
        double v = (endTime - startTime) / 1_000_000.0;
        double qps = (32 * 100) / (v / 1000.0);         // 每秒完成的查询次数
        System.out.printf("总耗时: %.2f ms, QPS: %.2f%n", v, qps);
        executor.shutdown();


    }



}
