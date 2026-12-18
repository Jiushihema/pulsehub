package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.common.UserContext;
import com.example.demo.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupon")
public class CouponController {


    @Autowired
    private CouponService couponService;
    @PostMapping("/{id}/seckill")
    public Result<Object> seckillUnsafe(@PathVariable Long couponId){
        Long currentUser = UserContext.getCurrentUser();
        return Result.success(couponService.sickillCoupon(couponId,currentUser));
    }
}
