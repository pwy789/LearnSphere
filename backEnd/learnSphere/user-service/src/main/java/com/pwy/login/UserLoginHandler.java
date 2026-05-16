package com.pwy.login;

import com.pwy.common.CustomException;
import com.pwy.common.Result;
import com.pwy.entity.dto.UserLoginDto;

public abstract class UserLoginHandler {

    private UserLoginHandler nextHandler;

    //设置下一个处理器链
    public void setNext(UserLoginHandler next) {
        this.nextHandler = next;
    }

    public abstract Result loginHandler(UserLoginDto dto);

    protected final Result next(UserLoginDto dto){
        if(this.nextHandler!=null){
           return this.nextHandler.loginHandler(dto);
        }
        //全部执行链路都执行完一遍了，表明流程结束
        throw new CustomException("没有执行链可以处理您的请求！");
    }
}
