package com.example.demo.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.text.DecimalFormat;

@Data
@TableName("wallets")
public class Wallet {
    @TableId(type= IdType.AUTO)
    private Long id;
    @NotNull
    private Long userId;
    private BigDecimal balance;
}
