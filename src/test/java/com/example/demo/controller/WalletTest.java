package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.UserContext;
import com.example.demo.dto.TransferRequest;
import com.example.demo.mapper.WalletMapper;
import com.example.demo.model.Wallet;
import com.example.demo.service.WalletService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

@SpringBootTest
public class WalletTest {

    @Autowired
    private WalletService walletService;


    @Autowired

    private WalletMapper walletMapper;
    @AfterEach
    public void clear(){
        walletMapper.delete(new LambdaQueryWrapper<Wallet>().eq(Wallet::getId,1L));
        walletMapper.delete(new LambdaQueryWrapper<Wallet>().eq(Wallet::getId,1L));
    }
    @BeforeEach
    public void add(){
        Wallet wallet = new Wallet();
        Wallet wallet1 = new Wallet();
        wallet.setUserId(1L);
        wallet.setBalance(BigDecimal.valueOf(100));
        wallet1.setUserId(2L);
        wallet1.setBalance(BigDecimal.valueOf(200));
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setBalance(BigDecimal.valueOf(50));
        transferRequest.setUserId(2L);
        walletMapper.insert(wallet);
        walletMapper.insert(wallet1);
    }

    @Test
    public void transAction(){

        walletService.transfer(1L,2L,BigDecimal.valueOf(50),false);



    }
}
