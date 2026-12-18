package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.mapper.CouponMapper;
import com.example.demo.mapper.CouponOrderMapper;
import com.example.demo.model.Coupon;
import com.example.demo.model.CouponOrder;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
                            couponService.sickillCoupon(coupon.getId(), uid);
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

        pool.shutdown();
    }
}
