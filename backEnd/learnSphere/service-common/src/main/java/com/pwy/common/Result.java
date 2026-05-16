package com.pwy.common;

import lombok.Data;

@Data
public class Result {

    private Integer code;

    private String message;

    private Object data;
    public static Result success(){
        Result r=new Result();
        r.code=200;
        return  r;
    }
    public static Result success(String message){
        Result r=new Result();
        r.code=200;
        r.message=message;
        return  r;
    }
    public static Result success(Object data){
        Result r=new Result();
        r.code=200;
        r.data=data;
        return  r;
    }
    public static  Result success(Object obj,String message){
        Result r=new Result();
        r.code=200;
        r.data=obj;
        r.message=message;
        return  r;
    }

    public static Result error(String message){
        Result r=new Result();
        r.code=404;
        r.data="";
        r.message=message;
        return  r;
    }
    public static Result error(Integer code,String message){
        Result r=new Result();
        r.code=code;
        r.data="";
        r.message=message;
        return  r;
    }
}
