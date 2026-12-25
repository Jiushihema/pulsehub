package com.example.demo.controller;

import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.common.Result;
import com.example.demo.common.UserContext;
import com.example.demo.model.CouponOrder;
import com.example.demo.service.CouponService;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupon")
public class CouponController {

    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CouponService couponService;
    @PostMapping("/{id}/seckill")
    public Result<Object> seckillUnsafe(@PathVariable("id") Long couponId){
        Long currentUser = UserContext.getCurrentUser();
        String lockKey="pulsehub:coupon"+couponId+":"+currentUser;
        RLock lock = redissonClient.getLock(lockKey);
        if(lock.tryLock()){
            try {
                return Result.success(couponService.safesell(couponId, currentUser));
            }finally {
                if(lock.isHeldByCurrentThread()){
                    lock.unlock();
                }
            }
        }else {
            throw new BizException(ErrorCode.BAD_REQUEST,"请勿重复提交");
        }

    }
}
