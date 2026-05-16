package com.pwy;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@MapperScan("com.pwy.repository")
@SpringBootApplication
@EnableFeignClients(basePackages = "com.pwy.clients")
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableAsync

public class CourseServiceApplication  {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class,args);
    }

}
