package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.UserContext;
import com.example.demo.dto.TransferRequest;
import com.example.demo.mapper.WalletMapper;
import com.example.demo.model.Wallet;
import com.example.demo.service.WalletService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testng.asserts.Assertion;

import java.math.BigDecimal;

@SpringBootTest
public class WalletTest {

    @Autowired
    private WalletService walletService;


    @Autowired

    private WalletMapper walletMapper;
    @AfterEach
    public void clear(){
        walletMapper.delete(new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId,1L));
        walletMapper.delete(new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId,2L));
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
        Assertions.assertEquals(0,new BigDecimal("50").compareTo(walletMapper.selectOne(
                new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId,1L)).getBalance()
        ));
    }

    @Test
    public void transferFail(){

        try {
            walletService.transfer(1L,2L,BigDecimal.valueOf(50),true);
        } catch (RuntimeException e) {
            Assertions.assertEquals(new BigDecimal("100.00"),walletMapper.selectOne(
                    new LambdaQueryWrapper<Wallet>().eq(Wallet::getUserId,1L)
            ).getBalance());
        }


    }
}
