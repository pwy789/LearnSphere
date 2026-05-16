package com.pwy.entity.other;

import com.pwy.config.WebSocketConfig;
import com.pwy.constants.WxLoginConstant;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Slf4j
@ServerEndpoint(value = "/wxLogin/{qrCodeId}",configurator = WebSocketConfig.class)
@Component
public class WxLoginEndpoint {

    @Autowired
    private StringRedisTemplate redisTemplate;

    //key为二维码唯一id,value为session会话
    private final Map<String,Session> sessionMap=new ConcurrentHashMap<>();
    @OnOpen
    public void onOpen(Session session, @PathParam("qrCodeId") String qrCodeId) {
          sessionMap.put(qrCodeId,session);
    }
    @OnMessage
    public void onMessage(String message,Session session){
        if(message.contains("close:")){
            //清除会话
            String qrCodeId = message.substring(message.indexOf("close:") + 6);
            sessionMap.remove(qrCodeId);
            //清除缓存
            redisTemplate.delete(WxLoginConstant.QRCODE_KEY_PRE+qrCodeId);
        }


    }
    @OnClose
    public void onClose(){

    }
    public Session getSession(String qrCodeId){
        return sessionMap.get(qrCodeId);
    }

}
