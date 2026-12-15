package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.common.UserContext;
import com.example.demo.dto.TransferRequest;
import com.example.demo.model.Wallet;
import com.example.demo.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@RequestMapping
@Controller("/api/wallets")
public class WalletController {

    @Autowired
    private WalletService walletService;



    @PostMapping

    public Result<Wallet> transfer(@RequestParam TransferRequest request, @RequestParam(defaultValue = "false") boolean mockerror){
        Long currentUser = UserContext.getCurrentUser();
        return Result.success(walletService.transfer(currentUser, request.getUserId(),request.getBalance(), mockerror));
    }
}
