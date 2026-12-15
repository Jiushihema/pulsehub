package com.example.demo.common;

public class UserContext {

    private static final ThreadLocal<Long> CURRENT_USER=new ThreadLocal<Long>();


    public static void setCurrentUser(Long id){
        CURRENT_USER.set(id);
    }
    public static Long getCurrentUser(){
        return CURRENT_USER.get();
    }

    public static void clear(){
        CURRENT_USER.remove();
    }
}
