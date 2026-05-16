package com.pwy;

import com.pwy.canal.CourseCanalHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@EnableFeignClients(basePackages = "com.pwy.clients")
public class SearchServiceApplication  implements CommandLineRunner {
    @Autowired
    private CourseCanalHandler courseCanalHandler;
    public static void main(String[] args) {
        SpringApplication.run(SearchServiceApplication.class,args);
    }

    @Override
    public void run(String... args) throws Exception {
        courseCanalHandler.run();
    }
}
