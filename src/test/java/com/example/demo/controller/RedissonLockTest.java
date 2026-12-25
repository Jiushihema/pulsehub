package com.example.demo.controller;

import com.example.demo.common.BizException;
import com.example.demo.common.UserContext;
import com.example.demo.mapper.CouponMapper;
import com.example.demo.model.Coupon;
import com.example.demo.service.CouponService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testng.asserts.Assertion;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@Testcontainers
public class RedissonLockTest {
    @Autowired
    private CouponController couponController;
    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis=new GenericContainer<>("redis:7").withExposedPorts(6379);
    @Autowired
    private CouponMapper couponMapper;

    @Test
    public void redissonlock() throws InterruptedException {

        Coupon coupon = new Coupon();
        coupon.setId(1234L);
        coupon.setStock(10);
        couponMapper.insert(coupon);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(20);
        AtomicInteger atomicInteger = new AtomicInteger();
        AtomicInteger atomicInteger1 = new AtomicInteger();
        ThreadPoolExecutor executor = new ThreadPoolExecutor(20, 40, 100, TimeUnit.HOURS, new ArrayBlockingQueue<>(1000));
        for(int i=0;i<20;i++){
            executor.submit(
                    () -> {
                        try {
                            start.await();
                            UserContext.setCurrentUser(1L);
                            couponController.seckillUnsafe(1234L);
                        } catch (BizException | InterruptedException e) {
                            if(e.getMessage().equals("请勿重复提交")){
                                atomicInteger.addAndGet(1);
                            }
                            if(e.getMessage().equals("一人限制一单")){
                                atomicInteger1.addAndGet(1);
                            }
                            throw new RuntimeException(e);
                        } finally {
                            end.countDown();
                        }
                    }
            );
        }
        start.countDown();
        end.await();
        executor.shutdown();
        Assertions.assertEquals(19,atomicInteger.get());
        System.out.println(atomicInteger1.get());
    }
}
