package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.UserContext;
import com.example.demo.mapper.WalletMapper;
import com.example.demo.model.Wallet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {


    @Autowired
    private WalletMapper walletMapper;
    @Transactional(rollbackFor = Exception.class)
    public Wallet transfer(Long fromUserId,Long toUserId, BigDecimal balance,boolean mockError){
        if(fromUserId.equals(toUserId) ){
            throw new IllegalArgumentException("不可以给自己转账");
        }
        LambdaQueryWrapper<Wallet> query=new LambdaQueryWrapper<>();
        query.eq(Wallet::getUserId,fromUserId);
        Wallet wallet = walletMapper.selectOne(query);
        if(balance.compareTo(wallet.getBalance())>=0){
            throw new IllegalArgumentException("余额不足");
        }
        wallet.setBalance(wallet.getBalance().subtract(balance));

        LambdaQueryWrapper<Wallet> quety1=new LambdaQueryWrapper<>();
        query.eq(Wallet::getUserId,toUserId);
        Wallet wallet1 = walletMapper.selectOne(query);
        wallet1.setBalance(wallet.getBalance().add(balance));
        walletMapper.update(query);
        walletMapper.update(quety1);
        if (mockError) {
            throw new RuntimeException("null");
        }
        return wallet;
    }
}
