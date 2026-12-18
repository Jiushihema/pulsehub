package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.common.UserContext;
import com.example.demo.dto.TransferRequest;
import com.example.demo.model.Wallet;
import com.example.demo.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RequestMapping("/api/wallets")
@RestController
public class WalletController {

    @Autowired
    private WalletService walletService;



    @PostMapping("transfer")
    public Result<Wallet> transfer(@Valid @RequestBody TransferRequest request, @RequestParam(defaultValue = "false") boolean mockerror){
        Long currentUser = UserContext.getCurrentUser();
        return Result.success(walletService.transfer(currentUser, request.getUserId(),request.getBalance(), mockerror));
    }
}
