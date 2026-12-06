package com.example.demo.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ResultTest {
    @Test
    void successTest(){
        Result<String> r=Result.success("success");
        Assertions.assertEquals(200,r.getCode());
        Assertions.assertEquals(400,r.getCode());

    }
    @Test
    void failTest(){

        Result<String> r=Result.fail(404,"失败",null);
        Assertions.assertEquals(100,r.getCode());
    }
}
