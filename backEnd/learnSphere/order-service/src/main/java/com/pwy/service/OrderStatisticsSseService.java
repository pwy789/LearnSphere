package com.pwy.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@Service
public class OrderStatisticsSseService {
    private final  long TIMEOUT=30 * 60 * 1000L;
    private  SseEmitter sseInstance=new SseEmitter(TIMEOUT);

    public SseEmitter connect(){
        if (sseInstance != null) {
            try {
                sseInstance.complete();
            } catch (Exception ignored) {}
        }

        sseInstance = new SseEmitter(TIMEOUT);
        registerCallbacksAfterStore();
        return sseInstance;
    }

    private  void registerCallbacksAfterStore() {
        // 连接关闭回调
        sseInstance.onCompletion(() -> {
            log.info("连接已关闭...");
        });

        // 超时回调
        sseInstance.onTimeout(() -> {
            log.info("连接已超时...");
        });

        // 错误回调
        sseInstance.onError((e) -> {
            log.error("错误：{}",e.getMessage());
        });
    }

    //关闭连接
    public void close(){
        sseInstance.complete();
    }
    //获取实例
    public SseEmitter get(){
        return sseInstance;
    }
}
