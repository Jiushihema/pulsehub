package com.example.demo.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("coupons")
public class Coupon {
    @TableId(type= IdType.AUTO)
    private Long id;
    @NotBlank
    @NotNull
    private String title;
    @NotNull
    private int stock;
    @NotNull
    private int versions;

}
