package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.BizException;
import com.example.demo.common.ErrorCode;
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
            throw new BizException(ErrorCode.BAD_REQUEST,"不可以给自己转账");
        }
        LambdaQueryWrapper<Wallet> query=new LambdaQueryWrapper<>();
        query.eq(Wallet::getUserId,fromUserId);
        Wallet wallet = walletMapper.selectOne(query);
        if(wallet==null){
            throw new BizException(ErrorCode.BAD_REQUEST,"钱包不存在");
        }
        if(balance.compareTo(wallet.getBalance())>0){
            throw new BizException(ErrorCode.BAD_REQUEST,"余额不足");
        }
        wallet.setBalance(wallet.getBalance().subtract(balance));

        LambdaQueryWrapper<Wallet> quety1=new LambdaQueryWrapper<>();
        quety1.eq(Wallet::getUserId,toUserId);
        Wallet wallet1 = walletMapper.selectOne(quety1);
        wallet1.setBalance(wallet1.getBalance().add(balance));
        walletMapper.updateById(wallet);
        walletMapper.updateById(wallet1);
        if (mockError) {
            throw new RuntimeException("null");
        }
        return wallet;
    }
}
