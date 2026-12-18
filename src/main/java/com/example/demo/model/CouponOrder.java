package com.example.demo.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("coupon_orders")
public class CouponOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    @NotNull
    private Long coupon_id;
    @NotNull
    private Long userId;
}
