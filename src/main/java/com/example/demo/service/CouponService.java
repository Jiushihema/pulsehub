package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
import com.example.demo.model.CouponOrder;
import com.example.demo.mapper.CouponMapper;
import com.example.demo.mapper.CouponOrderMapper;
import com.example.demo.model.Coupon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {
    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponOrderMapper couponOrderMapper;
//    @Transactional
//    public Coupon sickillCoupon(Long couponId, Long currentUser) {
//
//        Coupon coupon = couponMapper.selectById(couponId);
//        if(coupon==null ){
//           throw  new BizException(ErrorCode.BAD_REQUEST,"不存在该优惠券");
//        }
//        if(coupon.getStock()==0){
//            throw  new BizException(ErrorCode.BAD_REQUEST,"优惠券没了");
//        }
//        coupon.setStock(coupon.getStock()-1);
//        couponMapper.updateById(coupon);
//        CouponOrder couponOrder = new CouponOrder();
//        couponOrder.setCoupon_id(coupon.getId());
//        couponOrder.setUserId(currentUser);
//        couponOrderMapper.insert(couponOrder);
//        return coupon;
//    }


    @Transactional(rollbackFor = Exception.class)
    public CouponOrder safesell(Long couponId , Long currentId){
        int update = couponMapper.update(null, new LambdaUpdateWrapper<Coupon>()
                .eq(Coupon::getId, couponId)
                .gt(Coupon::getStock, 0)
                .setSql("stock=stock-1"));
        if(update==0){
            throw new BizException(ErrorCode.BAD_REQUEST,"优惠券不足");

        }
        CouponOrder couponOrder = new CouponOrder();
        couponOrder.setCoupon_id(couponId);
        couponOrder.setUserId(currentId);
        try {
            couponOrderMapper.insert(couponOrder);
        }catch (DuplicateKeyException e){
            throw new BizException(ErrorCode.BAD_REQUEST,"一人限制一单");
        }


        return couponOrder;
    }
}
