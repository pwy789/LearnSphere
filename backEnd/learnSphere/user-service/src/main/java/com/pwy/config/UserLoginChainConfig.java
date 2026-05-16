package com.pwy.config;

import com.pwy.login.UserLoginHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
//配置登录执行链路
@Configuration
public class UserLoginChainConfig {
    //这里的实例已根据Order注解按顺序排列好
    @Autowired
    private List<UserLoginHandler> userLoginChainConfigList;
    @Bean
    public UserLoginHandler  userLoginHandler(){
        int size = userLoginChainConfigList.size();
        if(size<2){
            throw new RuntimeException("请配置登录执行链！");
        }
        for (int i = 0; i < size-1; i++) {
            UserLoginHandler prevHandler=userLoginChainConfigList.get(i);
            UserLoginHandler nextHandler=userLoginChainConfigList.get(i+1);
            prevHandler.setNext(nextHandler);
        }
        //返回第一个执行链
        return userLoginChainConfigList.get(0);
    }
}
