package com.pwy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import cn.hutool.json.JSONUtil;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.pwy.entity.SystemRole;
import com.pwy.utils.JwtUtils;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
@MockBean(ServerEndpointExporter.class)
@SpringBootTest
public class UserServiceTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RestTemplate restTemplate;


    @Test
    void testRedisConnect(){
       redisTemplate.opsForValue().set("name","pwy",10, TimeUnit.SECONDS);
    }

    @Test
    void testMailSender(){
        System.out.println(mailSender);
    }
    //测试生成二维码
    @Test
    void testQrCode(){
        QrConfig qrConfig=new QrConfig(600,600);
        qrConfig.setErrorCorrection(ErrorCorrectionLevel.H); //设置二维码的错误校验级别,越高，即使不完整，也能扫出来
        QrCodeUtil.generate("https://www.baidu.com",qrConfig,new File("D:\\用户\\Desktop\\qrcodeH.jpg"));
    }
    @Test
    void testRestTemplate(){
        System.out.println(restTemplate);
    }

    @Test
    public void createToken(){

        SystemRole sr=new SystemRole();
        sr.setId("1");
        sr.setRole("admin");
        String token = JwtUtils.createToken(sr);
        System.out.println(token);
    }
    @Data
    class myUser{
        private int id;

        private String name;

        private LocalDateTime createTime;
    }
    @Test
    public void mapToObject(){
        Map<Object,Object> map=new HashMap<>();
        map.put("id",1);
        map.put("name","zs");
        map.put("createTime",LocalDateTime.now());
        myUser myUser = BeanUtil.mapToBean(map, myUser.class,false, CopyOptions.create());
        System.out.println(myUser);
    }
}
