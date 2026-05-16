package com.pwy.service;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseService {
    private final Map<String,SseEmitter> ssePool=new ConcurrentHashMap<>();

    private final long TIMEOUT=30 * 60 * 1000L;
    //建立连接
    public SseEmitter connect(String sessionId) {
        // 1. 先通过computeIfAbsent创建并存储SseEmitter（此时不注册回调）
        SseEmitter sseEmitter = ssePool.computeIfAbsent(sessionId, key -> {
            // 仅创建对象，不注册会修改Map的回调
            return new SseEmitter(TIMEOUT);
        });
        // 2. 确保对象已存入Map后，再注册回调（此时computeIfAbsent已执行完毕）
        registerCallbacksAfterStore(sessionId, sseEmitter);
        System.out.println("SSE连接成功: " + sessionId + ", 当前连接数：" + ssePool.size());
        return sseEmitter;

    }

    // 单独的回调注册方法，在computeIfAbsent之外执行
    private void registerCallbacksAfterStore(String sessionId, SseEmitter emitter) {
        // 连接关闭回调
        emitter.onCompletion(() -> {
            ssePool.remove(sessionId);
            System.out.println("SSE连接关闭: " + sessionId + ", 当前连接数: " + ssePool.size());
        });

        // 超时回调
        emitter.onTimeout(() -> {
            ssePool.remove(sessionId);
//            emitter.complete();
            System.out.println("SSE连接超时: " + sessionId + ", 当前连接数: " + ssePool.size());
        });

        // 错误回调
        emitter.onError((e) -> {
            ssePool.remove(sessionId);
            System.out.println("SSE连接错误: " + sessionId + ", 错误: " + e.getMessage() + ",当前连接数: " + ssePool.size());
        });
    }
    //关闭连接
    public void close(String sessionId){
        SseEmitter sseEmitter = ssePool.get(sessionId);
        if(sseEmitter!=null){
            sseEmitter.complete();
        }
        ssePool.remove(sessionId);
    }
    //获取实例
    public SseEmitter get(String sessionId){
        return ssePool.get(sessionId);
    }
}
