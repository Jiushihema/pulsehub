package com.example.demo.service;

import com.example.demo.mapper.WalletMapper;
import com.example.demo.model.Wallet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.event.WindowListener;
import java.math.BigDecimal;
import java.sql.Time;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class WalletServiceTest {
    @InjectMocks
    private WalletService walletService;

    @Mock
    private WalletMapper walletMapper;

    @Test
    public void transferfailcount(){

        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("20"));
        when(walletMapper.selectOne(any())).thenReturn(wallet);
        Assertions.assertThrows(RuntimeException.class, ()-> walletService.transfer(
                1L,2L,new BigDecimal("100"),true
        ));

        //verify(walletService, times(0)).transfer(any(),any(),any(),anyBoolean());
        verify(walletMapper,times(0)).updateById(any(Wallet.class));
    }

    @Test
    public void transfersuccess(){


        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("20"));
        Wallet wallet1 = new Wallet();
        wallet1.setBalance(new BigDecimal("100"));

        wallet.setUserId(1L);
        wallet1.setUserId(2L);
        walletMapper.insert(wallet);
        walletMapper.insert(wallet1);

        when(walletMapper.selectOne(any())).thenReturn(wallet,wallet1);
        walletService.transfer(1L,2L,new BigDecimal("10"),false);
        verify(walletMapper,times(2)).updateById(any(Wallet.class));
    }
}
