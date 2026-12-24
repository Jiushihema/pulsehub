package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.mapper.CouponMapper;
import com.example.demo.mapper.CouponOrderMapper;
import com.example.demo.model.Coupon;
import com.example.demo.model.CouponOrder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
public class CouponOrderTest {


    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponOrderMapper couponOrderMapper;

    @Autowired
    private CouponService couponService;


    @Test
    public void scksell() throws InterruptedException {
        Coupon coupon = new Coupon();
        coupon.setStock(10);
        coupon.setTitle("1");
        coupon.setVersions(1);
        couponMapper.insert(coupon);
        ExecutorService pool = Executors.newFixedThreadPool(200);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(200);
        for(int i=0;i<200;i++){
            long uid=i;
            pool.submit(()->{
                        try {
                            start.await();
                            couponService.safesell(coupon.getId(), uid);
                        } catch (Exception e) {

                        } finally {
                            end.countDown();
                        }
            }

            );
        }
        start.countDown();
        end.await();
        LambdaQueryWrapper<CouponOrder> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
        objectLambdaQueryWrapper.eq(CouponOrder::getCoupon_id,coupon.getId());
        System.out.println(couponOrderMapper.selectCount(objectLambdaQueryWrapper));
        Assertions.assertEquals(couponMapper.selectById(coupon.getId()),0);
        Assertions.assertEquals(couponOrderMapper.selectCount(new LambdaQueryWrapper<CouponOrder>().eq(
                CouponOrder::getCoupon_id,coupon.getId()
        )),10L);
        pool.shutdown();
    }
    @BeforeEach
    public void makeThick(){
        Coupon coupon = new Coupon();
        coupon.setTitle("test");
        coupon.setStock(10);
        coupon.setVersions(1);
        coupon.setId(99L);
        couponMapper.insert(coupon);
    }
    @AfterEach
    public void dele(){
        couponMapper.deleteById(99L);
    }
    @Test
    public void onethickperPerson() throws InterruptedException {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(50,
                50,
                1000, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100));
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(50);
        AtomicInteger atomicInteger = new AtomicInteger();

        for(int i=0;i<50;i++){
            Long uid= (long) (i+999);
            executor.submit(
                    () -> {
                        try {
                            start.await();
                            couponService.safesell(99L, uid);
                            atomicInteger.incrementAndGet();
                        } catch (InterruptedException e) {
                            ;
                        } finally {
                            end.countDown();

                        }

                    }
            );
        }
        start.countDown();
        end.await();
        //Assertions.assertEquals(atomicInteger.get(),1);
        Assertions.assertEquals(10,couponOrderMapper.selectCount(new LambdaQueryWrapper<CouponOrder>()
                .eq(CouponOrder::getCoupon_id,99L)));
    }





}
